from lxml import etree
import re
from datetime import datetime

# ------------------------------------------------------------------
# The goal of this script is to generate a fake SAF MTD with sufficient information for GDAL to perform orthorectification
# The input is a Datastrip Metadata
# The output will be the MTDSAF file required by gdal
# Structure of folders expected for orthorectification:
#      PRODUCT_FOLDER
#         DATASTRIP
#             <DATASTRIP_NAME>
#                   <datastrip_metadata>.xml
#                   [...]
#         GRANULE
#             [...]
#         <safe_metadata.xml>
# ------------------------------------------------------------------

ds_file = "YOUR_INPUT_datastrip_metadata.xml" # Example S2C_MSIL1B_20251022T131154_N9904_R999_20241123T085032.SAFE/DATASTRIP/S2C_OPER_MSI_L1B_DS_2BPS_20251022T131154_S20241123T085032_N99.04/S2C_OPER_MTD_L1B_DS_2BPS_20251022T131154_S20241123T085032.xml
out_file = "YOUR_OUTPUT_safe_metadata.xml" # Example S2C_MSIL1B_20251022T131154_N9904_R999_20241123T085032.SAFE/S2C_MSIL1B_20251022T131154_N9904_R999_20241123T085032.SAFE.xml
# PLEASE RESPECT THE NAMING CONVENTION of the SAFMTD so that gdal can find it.

# OPEN your DATASTRIP metadata and copy/pas the PSD version
PDMC_NS = "PSD_VERSION" # Example: "https://psd-15.sentinel2.eo.esa.int/PSD/User_Product_Level-1B.xsd"

# ------------------------------------------------------------------
# Parse datastrip
# ------------------------------------------------------------------
tree = etree.parse(ds_file)
root = tree.getroot()


# ------------------------------------------------------------------
# Datastrip identifier (robuste)
# ------------------------------------------------------------------
datastrip_id = root.get("datastripIdentifier")

if not datastrip_id:
    # fallback depuis le nom de fichier
    m = re.search(r"(S2[AB]_OPER_MTD_L1B_DS[^.]+)", ds_file)
    if m:
        datastrip_id = m.group(1)
    else:
        raise RuntimeError("❌ Impossible to detect datastripIdentifier")

print("✅ DatastripIdentifier:", datastrip_id)


# ------------------------------------------------------------------
# Collect granules + sensing times (ROBUST)
# ------------------------------------------------------------------
granules = {}

for g in root.xpath("//*[local-name()='Granule']"):
    gid = g.get("granuleId")
    if not gid:
        continue

    # Robust timestamp extraction
    m = re.search(r"_S(\d{8}T\d{6})", gid)
    if not m:
        print(f"⚠️ Timestamp not found in: {gid}")
        continue

    sensing_time = datetime.strptime(m.group(1), "%Y%m%dT%H%M%S")
    granules[gid] = sensing_time

# Sécurité absolue
if not granules:
    raise RuntimeError("❌ No valide granule found in MTD_L1B_DS")

# ------------------------------------------------------------------
# Product times
# ------------------------------------------------------------------
product_start = min(granules.values())
product_stop  = max(granules.values())
generation = datetime.utcnow().replace(microsecond=0)

# ------------------------------------------------------------------
# Build PDMC root (namespace CORRECT)
# ------------------------------------------------------------------
pdmc = etree.Element(
    f"{{{PDMC_NS}}}Level-1B_User_Product",
    nsmap={None: PDMC_NS}
)

general = etree.SubElement(pdmc, "General_Info")
prod = etree.SubElement(general, "Product_Info")

etree.SubElement(prod, "PRODUCT_START_TIME").text = product_start.isoformat() + "Z"
etree.SubElement(prod, "PRODUCT_STOP_TIME").text  = product_stop.isoformat() + "Z"
etree.SubElement(prod, "PROCESSING_LEVEL").text   = "Level-1B"
etree.SubElement(prod, "PRODUCT_TYPE").text       = "S2MSI1B"
etree.SubElement(prod, "GENERATION_TIME").text    = generation.isoformat() + "Z"

# ------------------------------------------------------------------
# Granule list (triée temporellement)
# ------------------------------------------------------------------
org = etree.SubElement(prod, "Product_Organisation")
glist = etree.SubElement(org, "Granule_List")

for gid, _ in sorted(granules.items(), key=lambda x: x[1]):
    g = etree.SubElement(
        glist,
        "Granule",
        datastripIdentifier=datastrip_id,
        granuleIdentifier=gid,
        imageFormat="JPEG2000"
    )

    # Remove processing baseline (Nxx.yy) from granule ID
    clean_gid = re.sub(r"_N\d{2}\.\d{2}", "", gid)

    for band in [
        "B01","B02","B03","B04","B05","B06","B07",
        "B08","B8A","B09","B10","B11","B12"
    ]:
        etree.SubElement(g, "IMAGE_ID").text = f"{clean_gid}_{band}"

# ------------------------------------------------------------------
# Add qurey_option as static block
# ------------------------------------------------------------------
query_options_xml = f"""
<Query_Options completeSingleTile="false">
    <Area_Of_Interest>
        <Bbox>
            <LOWER_CORNER>-90.0 -180.0</LOWER_CORNER>
            <UPPER_CORNER>90.0 180.0</UPPER_CORNER>
        </Bbox>
    </Area_Of_Interest>

    <FULL_SWATH_DATATAKE>false</FULL_SWATH_DATATAKE>
    <PREVIEW_IMAGE>false</PREVIEW_IMAGE>

    <Band_List>
        <BAND_NAME>B12</BAND_NAME>
        <BAND_NAME>B11</BAND_NAME>
        <BAND_NAME>B10</BAND_NAME>
        <BAND_NAME>B8A</BAND_NAME>
        <BAND_NAME>B9</BAND_NAME>
        <BAND_NAME>B8</BAND_NAME>
        <BAND_NAME>B7</BAND_NAME>
        <BAND_NAME>B6</BAND_NAME>
        <BAND_NAME>B5</BAND_NAME>
        <BAND_NAME>B4</BAND_NAME>
        <BAND_NAME>B3</BAND_NAME>
        <BAND_NAME>B2</BAND_NAME>
        <BAND_NAME>B1</BAND_NAME>
    </Band_List>

    <METADATA_LEVEL>Expertise</METADATA_LEVEL>

    <Aux_List productLevel="Level-1B">
        <aux>
            <GIPP>NO</GIPP>
        </aux>
        <aux>
            <IERS>NO</IERS>
        </aux>
    </Aux_List>

    <PRODUCT_FORMAT>SAFE_COMPACT</PRODUCT_FORMAT>
    <AGGREGATION_FLAG>false</AGGREGATION_FLAG>
    <SINGLE_TILE>false</SINGLE_TILE>
</Query_Options>
"""


# Parse XML fragment and append it
query_options_elem = etree.fromstring(query_options_xml)
prod.append(query_options_elem)


# ------------------------------------------------------------------
# Write file
# ------------------------------------------------------------------
etree.ElementTree(pdmc).write(
    out_file,
    xml_declaration=True,
    encoding="UTF-8",
    pretty_print=True
)

print(f"✅ MTDSAF generated: {out_file}")

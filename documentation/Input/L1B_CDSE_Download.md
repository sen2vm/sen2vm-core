[README](../../README.md)

* [HOWTO](../Usage/HOWTO.md)
* [Inputs description](../Input/input_description.md)

  * [How to Download L1B Data from CDSE](../Input/L1B_CDSE_Download.md)
  * [How to Download Copernicus DEM for Sen2VM](../Input/DEM_CDSE_Download.md)

* Outputs description:

  * [Direct location grids](../Output/output_direct_loc.md)
  * [Inverse location grids](../Output/output_inverse_loc.md)
  * [Output grids usage](../Output/output_grids_usage.md)
  * [Notebooks](../../sen2vm-notebook/README_Notebooks.md)


# How to Download Sentinel-2 L1B Data from Copernicus Data Space Browser


**Prerequisite:** Expert User access (Sentinel-2 L1B products are only available to expert users on request):refs[1-2,65]


## Introduction

This guide explains how to download **Sentinel-2 Level-1B** (S2, L1B) data from the [Copernicus Data Space Browser](https://browser.dataspace.copernicus.eu/) at format EUP.COMPACT_SAFE, compatible with Sen2VM. Sentinel-2 L1B products are raw data requiring expert knowledge for orthorectification and processing. Access to these products is restricted to **expert users** only:refs[3-2,65].

> [!IMPORTANT]
> To access Sentinel-2 L1B data, you must submit a request via the [FAQ section](https://documentation.dataspace.copernicus.eu/FAQ.html) of the Copernicus Data Space Ecosystem.


## Step-by-Step Download Process

### 1. Access the Copernicus Data Space Browser

Go to [https://browser.dataspace.copernicus.eu/](https://browser.dataspace.copernicus.eu/) and log in.
![Browser Homepage](../../assets/images/L1B_CDSE_Download_AccessBrowser_01.png)

---

### 2. Define Area of Interest (AOI)

Click the polygon icon in the top-right corner to define your AOI.

![Define AOI - Step 1](../../assets/images/L1B_CDSE_Download_DefineAOI_02.png)

You can:

* Draw a polygon manually,
* Upload a file (e.g., GeoJSON, KML, WKT),
* Paste a WKT string (e.g., `POLYGON((30.7857 29.8194, 30.7857 30.2694, 31.6857 30.2694, 31.6857 29.8194, 30.7857 29.8194))` for a 50km square centered on Cairo).

![Define AOI - Step 2](../../assets/images/L1B_CDSE_Download_DefineAOIGeometry_03.png)

---

### 3. Switch to Search Mode

Go to the **Search** tab (upper left) and select **"Sentinel-2"** from the mission list.
Choose the satellite (SA, SB, SC) and the product type.

![Select Sentinel-2](../../assets/images/L1B_CDSE_Download_SetMissionParameters_04.png)

---

### 4. Set Date Range

Use the timeline at the bottom to select your desired date range.

![Set Date](../../assets/images/L1B_CDSE_Download_SetDateRange_05.png)

---

### 5. Select Product and View Metadata

Click on a product, then the information icon (i) to view metadata.

![View Metadata](../../assets/images/L1B_CDSE_Download_SelectProductViewMetadata_06.png)

---

### 6. Choose Sentinel2\:L1B Workflow

In the product details, select the **"Sentinel2\:L1B"** workflow (in `WORKFLOWS`, below `ATTRIBUTES`)

![Select L1B Workflow](../../assets/images/L1B_CDSE_Download_ChooseL1BWorkflow_07.png)

---

### 7. Configure Workflow Options

Set processing options (e.g., by AOI or tile).
For this example, use the AOI defined earlier.

![Configure Options](../../assets/images/L1B_CDSE_Download_ConfigureWorkflowOptions_08.png)

---

### 8. Submit Processing Order

Click **"Order Processing"** to submit your request.

![Submit Order](../../assets/images/L1B_CDSE_Download_SubmitProcessingOrder_09.png)

---

### 9. Monitor Processing Status

Check the **"Processing Status"** tab on the left for updates.

![Monitor Status - Step 1](../../assets/images/L1B_CDSE_Download_MonitorProcessingStatus_10.png)

![Monitor Status - Step 2](../../assets/images/L1B_CDSE_Download_MonitorProcessingStatusStep2_11.png)

---

### 10. Download Completed Product

Once the status is **"Completed"**, download the product.

![Download Product - Step 1](../../assets/images/L1B_CDSE_Download_DownloadCompletedProductStep1_12.png)

![Download Product - Step 2](../../assets/images/L1B_CDSE_Download_DownloadCompletedProductStep2_13.png)

---

### 11. Verify Product Completeness

After downloading, check that the product is **complete**: the number of granules actually present in the product must match the number of granules announced in the datastrip metadata.

* **In the product:** count the number of subfolders in the **GRANULE** folder (each subfolder is one granule).
* **In the datastrip:** open the datastrip metadata file  
  `DATASTRIP/<Datastrip_reference>/<Datastrip_metadata>.xml`  
  (e.g. `DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_..._N05.00/S2A_OPER_MTD_L1B_DS_DPRM_....xml`).  
  The list of granules is under  
  **`Level-1B_DataStrip_ID` → `Image_Data_Info` → `Granules_Information` → `Detector_List` → `Detector` → `Granule_List`**.  
  Each `<Granule>` element (with attribute `granuleId`) corresponds to one expected granule. You can take the count from any one detector’s `Granule_List`, as all detectors reference the same set of granules.

The number of folders in **GRANULE** must equal the number of `<Granule>` entries in the datastrip. If not, the product may be incomplete (e.g. partial download or workflow issue).

---

## Notes and Warnings

> [!NOTE]
> Sentinel-2 L1B products are only available to **expert users** and require a specific request:refs[25-2,65].

> [!NOTE]
> Sen2VM notebooks does not work with products in PDI format. For more information, see the Sentinel-2 Product specification document: [S2-PDGS-CS-DI-PSD-V15.0](https://sentinels.copernicus.eu/documents/d/sentinel/s2-pdgs-cs-di-psd-v15-0).
> HOWEVER, if you don't have the SAFMTD (from SAFE format) and that you then have a PDI, you can construct a sufficient FAKE SAFMTD with [pdi2safe.py](../assets/scripts/pdi2safe.py) conversion script from the DATASTRIP metadata

> [!WARNING]
> Ensure you have the necessary permissions and expertise to handle L1B data.

> [!TIP]
> For more details, refer to the [official documentation](https://documentation.dataspace.copernicus.eu/Data/SentinelMissions/Sentinel2.html) :refs[27-2].

> [!CAUTION]
> In case of problems or difficulties downloading L1B products with the Sentinel2:L1B workflow (e.g. incomplete product, failed order, access issues), **open a support ticket with the Copernicus Data Space Ecosystem (CDSE)** via the [Support portal](https://documentation.dataspace.copernicus.eu/Support.html) or by submitting a request at [CDSE Help Centre](https://helpcenter.dataspace.copernicus.eu/hc/en-gb/requests/new).

---

## References

* [Copernicus Data Space Browser Documentation](https://documentation.dataspace.copernicus.eu/Applications/Browser.html)
* [Sentinel-2 L1B Product Description](https://documentation.dataspace.copernicus.eu/Data/SentinelMissions/Sentinel2.html)

---

[README](../../README.md)

* [HOWTO](../Usage/HOWTO.md)
* [Inputs description](../Input/input_description.md)

  * [How to Download L1B Data from CDSE](../Input/L1B_CDSE_Download.md)
  * [How to Download Copernicus DEM for Sen2VM](../Input/DEM_CDSE_Download.md)

* Outputs description:

  * [Direct location grids](../Output/output_direct_loc.md)
  * [Inverse location grids](../Output/output_inverse_loc.md)
  * [Output grids usage](../Output/output_grids_usage.md)
  * [Notebooks](../../sen2vm-notebook/README_Notebooks.md)

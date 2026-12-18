/** Copyright 2024-2025, CS GROUP, https://www.cs-soprasteria.com/
*
* This file is part of the Sen2VM Core project
*     https://gitlab.acri-cwa.fr/opt-mpc/s2_tools/sen2vm/sen2vm-core
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*     https://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.*/

package esa.sen2vm.input;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.commons.cli.CommandLine;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import esa.sen2vm.enums.BandInfo;
import esa.sen2vm.exception.Sen2VMException;
import esa.sen2vm.utils.PathUtils;
import esa.sen2vm.utils.Sen2VMConstants;

/**
 * Read the configuration file
 */
public class Configuration extends InputFileManager
{
    private static final Logger LOGGER = Logger.getLogger(Configuration.class.getName());

    // This should match src/main/resources/schema_config.json
    public final class ConfigJsonKeys
    {
        private ConfigJsonKeys(){};
        public static final String L1B_PRODUCT = "l1b_product";
        public static final String GIPP_FOLDER = "gipp_folder";
        public static final String GIPP_VERSION_CHECK = "gipp_version_check";
        public static final String DEM = "dem";
        public static final String DEM_PATH = "dem_path";
        public static final String DEM_HAS_OVERLAPPPING_PIXEL = "has_overlapping_pixels";
        public static final String GEOID = "geoid";
        public static final String IERS = "iers";
        public static final String OPERATION = "operation";
        public static final String DEACTIVATE_AVAILABLE_REFINING = "deactivate_available_refining";
        public static final String DEACTIVATE_INS_RAW_SHIFT = "deactivate_ins_raw_shift";
        public static final String EXPORT_ALT = "export_alt";
        public static final String STEPS = "steps";
        public static final String STEP_10M_BANDS = "10m_bands";
        public static final String STEP_20M_BANDS = "20m_bands";
        public static final String STEP_60M_BANDS = "60m_bands";
        public static final String INVERSE_LOC_ADDITIONAL_INFO = "inverse_location_additional_info";
        public static final String INVERSE_ULX = "ul_x";
        public static final String INVERSE_ULY = "ul_y";
        public static final String INVERSE_LRX = "lr_x";
        public static final String INVERSE_LRY = "lr_y";
        public static final String INVERSE_REFERENTIAL = "referential";
        public static final String INVERSE_OUTPUT_FOLDER = "output_folder";
    }

    private String configPath;
    private String l1bProduct;
    private String gippFolder;
    private boolean gippVersionCheck = Sen2VMConstants.AUTO_GIPP_SELECTION;
    private String dem;
    private boolean demHasOverlappingPixels;
    private String geoid;
    private String iers = "";
    private String operation;
    private boolean deactivateRefining = Sen2VMConstants.DEACTIVATE_REFINING;
    private double step_band10m;
    private double step_band20m;
    private double step_band60m;
    private boolean exportAlt = Sen2VMConstants.EXPORT_ALT;
    //Only for inverse location
    private double ul_x;
    private double ul_y;
    private double lr_x;
    private double lr_y;
    private String referential;
    private String outputFolder;
    //For INS-RAW correction due to https://esa-cams.atlassian.net/browse/GSANOM-22074
    private boolean ignoreInsRawShifts = false;

    /**
     * Constructor
     * @param configPath path to the JSON configuration file
     * @throws Sen2VMException
     */
    public Configuration(CommandLine commandLine) throws Sen2VMException
    {
        // Read arguments from command line options
        this.operation = commandLine.getOptionValue(OptionManager.OPT_OPERATION_SHORT).toLowerCase();

        if ( !this.operation.equals(Sen2VMConstants.DIRECT) && !this.operation.equals(Sen2VMConstants.INVERSE))
        {
            LOGGER.log(Level.SEVERE,"Operation {0} is not allowed. Only direct or inverse are possible. Please see help for launch parameters.", new Object[]{this.operation});
            throw new Sen2VMException("Operation " + this.operation + " is not allowed. Only direct or inverse are possible. Please see help for launch parameters.");
        }

        this.l1bProduct = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_L1B_SHORT));
        
        this.gippFolder = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_GIPP_SHORT));

        this.dem = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_DEM_SHORT));

        String hasOverlappingPixel = commandLine.getOptionValue(OptionManager.OPT_OVERLAPPING_DEM_LONG);
        this.demHasOverlappingPixels = false;
        switch (hasOverlappingPixel.toLowerCase()) {
            case "true":
                this.demHasOverlappingPixels = true;
                break;
            case "false":
                // Value is already initialized at false
                break;
            default:
                LOGGER.log(Level.SEVERE, "Command line argument for dem_overlapping_pixels must be True of False and not: {0}. Please see help for launch parameters.", new Object[]{hasOverlappingPixel});
                throw new Sen2VMException("Command line argument for dem_overlapping_pixels must be True of False and not: " + hasOverlappingPixel + ". Please see help for launch parameters.");
        }
        
        this.geoid = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_GEOID_SHORT));
        
        // convert the string array to an double array
        Double[] stepsValues = Arrays.stream(commandLine.getOptionValues(OptionManager.OPT_STEP_SHORT)).map(Double::valueOf).toArray(Double[]::new);

        this.step_band10m = stepsValues[0];
        this.step_band20m = stepsValues[1];
        this.step_band60m = stepsValues[2];

        // Optional parameters
            
        if (commandLine.hasOption(OptionManager.OPT_IERS_SHORT))
        {
            LOGGER.info("Reading IERS file at: " + commandLine.getOptionValue(OptionManager.OPT_IERS_SHORT));
            this.iers = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_IERS_SHORT));
        }
        
        // By default we want the check of GIPP version. The option deactivate the check
        if (commandLine.hasOption(OptionManager.OPT_DEACTIVATE_AUTO_GIPP_SELECTION_SHORT))
        {
            this.gippVersionCheck  = false;
        }
        else
        { // We let the check
            this.gippVersionCheck = true;
        }

        // By default we want the refining. The option deactivate the refining
        if (commandLine.hasOption(OptionManager.OPT_IGNORE_REFINING_SHORT))
        {
            this.deactivateRefining = true;
        }
        else
        { // We let the refining
            this.deactivateRefining = false;
        }
        
        // By default we don't want to export the altitude in the direct loc grid. The option export the altitude
        if (commandLine.hasOption(OptionManager.OPT_EXPORT_ALT_SHORT))
        {
            this.exportAlt = ! Sen2VMConstants.EXPORT_ALT;
        }
        else
        { // We don't export the altitude
            this.exportAlt = Sen2VMConstants.EXPORT_ALT;
        }

        // For inverse location
        if (operation.equals(Sen2VMConstants.INVERSE))
        {
            // at this stage the inverse loc options exist
            this.referential = commandLine.getOptionValue(OptionManager.OPT_REFERENTIAL_SHORT);
            this.ul_x =  Double.parseDouble(commandLine.getOptionValue(OptionManager.OPT_ULX_SHORT));
            this.ul_y =  Double.parseDouble(commandLine.getOptionValue(OptionManager.OPT_ULY_SHORT));
            this.lr_x =  Double.parseDouble(commandLine.getOptionValue(OptionManager.OPT_LRX_SHORT));
            this.lr_y =  Double.parseDouble(commandLine.getOptionValue(OptionManager.OPT_LRY_SHORT));
            this.outputFolder = PathUtils.checkPath(commandLine.getOptionValue(OptionManager.OPT_OUTPUT_FOLDER_SHORT));
        }

        //For INS-RAW correction due to https://esa-cams.atlassian.net/browse/GSANOM-22074 
        // By default we want to keep the shifts.
        if (commandLine.hasOption(OptionManager.OPT_DEACTIVATE_INS_RAW_SHIFT_SHORT))
        {
            this.ignoreInsRawShifts = true;
        }
        else
        { // We keep the shifts
            this.ignoreInsRawShifts = false;
        }
    }

    /**
     * Constructor
     * @param configPath path to the JSON configuration file
     * @throws Sen2VMException
     */
    public Configuration(String configPath) throws Sen2VMException
    {
        this.configPath = configPath;
        InputStream schemaStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(Sen2VMConstants.JSON_SCHEMA_CONFIG);
        
        if (schemaStream == null)
        {
            throw new Sen2VMException("Impossible to find the JSON schema for configuration file: " + Sen2VMConstants.JSON_SCHEMA_CONFIG);
        }
        // Check if the JSON file is correct
        checkSchema(this.configPath, schemaStream);
        parse(this.configPath);
    }

    /**
     * Parse JSON configuration file
     * @param jsonFilePath path to the JSON configuration file
     * @throws Sen2VMException
     */
    public void parse(String jsonFilePath) throws Sen2VMException
    {
        LOGGER.info("Parsing file " + jsonFilePath);
        
        try (InputStream fis = new FileInputStream(jsonFilePath))
        {
            JSONObject jsonObject = new JSONObject(new JSONTokener(fis));

            this.l1bProduct = PathUtils.checkPath(jsonObject.getString(ConfigJsonKeys.L1B_PRODUCT));
            this.gippFolder = PathUtils.checkPath(jsonObject.getString(ConfigJsonKeys.GIPP_FOLDER));
            JSONObject demJson = jsonObject.getJSONObject(ConfigJsonKeys.DEM);
            this.dem = PathUtils.checkPath(demJson.getString(ConfigJsonKeys.DEM_PATH));
            this.demHasOverlappingPixels = demJson.getBoolean(ConfigJsonKeys.DEM_HAS_OVERLAPPPING_PIXEL);
            this.geoid = PathUtils.checkPath(jsonObject.getString(ConfigJsonKeys.GEOID));

            this.operation = jsonObject.getString(ConfigJsonKeys.OPERATION);

            JSONObject steps = jsonObject.getJSONObject(ConfigJsonKeys.STEPS);
            this.step_band10m = steps.getDouble(ConfigJsonKeys.STEP_10M_BANDS);
            this.step_band20m = steps.getDouble(ConfigJsonKeys.STEP_20M_BANDS);
            this.step_band60m = steps.getDouble(ConfigJsonKeys.STEP_60M_BANDS);

            this.exportAlt = jsonObject.getBoolean(ConfigJsonKeys.EXPORT_ALT);

            // Optional parameters
            if (jsonObject.has(ConfigJsonKeys.GIPP_VERSION_CHECK))
            {
                this.gippVersionCheck = jsonObject.getBoolean(ConfigJsonKeys.GIPP_VERSION_CHECK);
            }
            if (jsonObject.has(ConfigJsonKeys.IERS))
            {
                this.iers = jsonObject.getString(ConfigJsonKeys.IERS);
                LOGGER.info("Reading IERS file at: " + this.iers);
                PathUtils.checkPath(this.iers);
            }
            if (jsonObject.has(ConfigJsonKeys.DEACTIVATE_AVAILABLE_REFINING))
            {
                this.deactivateRefining = jsonObject.getBoolean(ConfigJsonKeys.DEACTIVATE_AVAILABLE_REFINING);
            }

            // Check the type of location: direct or inverse
            if (this.operation.equals(Sen2VMConstants.INVERSE))
            {
                if (!jsonObject.has(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO))
                {
                    throw new Sen2VMException("Error inverse_location_additional_info parameter initialization is required when using inverse operation");
                }
                else
                {
                    JSONObject inverseLoc = jsonObject.getJSONObject(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
                    this.ul_x = inverseLoc.getDouble(ConfigJsonKeys.INVERSE_ULX);
                    this.ul_y = inverseLoc.getDouble(ConfigJsonKeys.INVERSE_ULY);
                    this.lr_x = inverseLoc.getDouble(ConfigJsonKeys.INVERSE_LRX);
                    this.lr_y = inverseLoc.getDouble(ConfigJsonKeys.INVERSE_LRY);
                    this.referential = inverseLoc.getString(ConfigJsonKeys.INVERSE_REFERENTIAL);
                    this.outputFolder = inverseLoc.getString(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER);
                }
            }

            // Check the type of location: direct or inverse
            if (jsonObject.has(ConfigJsonKeys.DEACTIVATE_INS_RAW_SHIFT))
            {
                this.ignoreInsRawShifts = jsonObject.getBoolean(ConfigJsonKeys.DEACTIVATE_INS_RAW_SHIFT);
            }
        }
        catch (JSONException | IOException e)
        {
            throw new Sen2VMException("Problem while reading JSON configuration file " + jsonFilePath + ": ", e);
        }
    }

    /**
     * Get the datastrip file path
     * @return the datastrip file path
     * @throws Sen2VMException
     */
    public String getDatastripFilePath() throws Sen2VMException
    {
        return PathUtils.getDatastripFilePath(l1bProduct);
    }

    /**
     * Get the operation
     * @return the operation (direct, inverse)
     */
    public String getOperation()
    {
        return operation;
    }

    /**
     * Get the L1B product folder
     * @return the L1B product folder
     */
    public String getL1bProduct()
    {
       return l1bProduct;
    }

    /**
     * Get the GIPP folder
     * @return the GIPP folder
     */
    public String getGippFolder()
    {
        return gippFolder;
    }

    /**
     * Get the boolean which, if set to false, will deactivate the
     * version check made on each GIPP to ensure compatibility
     * @return deactivate the GIPP version check if false (true by default) 
     */
    public Boolean getGippVersionCheck()
    {
        return gippVersionCheck;
    }

    /**
     * Get the DEM folder
     * @return the DEM folder
     */
    public String getDem()
    {
       return dem;
    }

    /**
     * Get the boolean saying if DEM has overlapping pixels
     * @return boolean saying if DEM has overlapping pixels
     */
    public Boolean getDemHasOverlappingPixels()
    {
       return demHasOverlappingPixels;
    }

    /**
     * Get the geoid folder
     * @return the geoid folder
     */
    public String getGeoid()
    {
       return geoid;
    }

    /**
     * Get the IERS bulletin file
     * @return the IERS bulletin file
     */
    public String getIers()
    {
       return iers;
    }

    /**
     * Get the boolean that tell if we want to deactivate the refining or not
     * @return deactivate refining if true (false by default)
     */
    public Boolean getDeactivateRefining()
    {
       return deactivateRefining;
    }
    
    /**
     * Get the boolean which, if set to false, will deactivate the
     * saving of the altitude in the direct location grid
     * @return activate the saving of altitude if true (false by default)
     */
    public Boolean getExportAlt()
    {
        return exportAlt;
    }
    
    /**
     * Get the step of 10m band
     * @return the step for 10m band (pixels)
     */
    public double getStepBand10m()
    {
       return this.step_band10m;
    }

    /**
     * Get the step of 20m band
     * @return the step for 20m band (pixels)
     */
    public double getStepBand20m()
    {
       return this.step_band20m;
    }

    /**
     * Get the step of 60m band
     * @return the step for 60m band (pixels)
     */
    public double getStepBand60m()
    {
       return this.step_band60m;
    }
    
    /**
     * Get the step for a given band
     * @param bandInfo
     * @return the step for a given band (pixels)
     */
    public double getStepFromBandInfo(BandInfo bandInfo)
    {
        double step;
        switch((int) bandInfo.getPixelHeight())
        {
            case Sen2VMConstants.RESOLUTION_10M:
                step = this.getStepBand10m();
                break;
            case Sen2VMConstants.RESOLUTION_20M:
                step = this.getStepBand20m();
                break;
            default:
                step = this.getStepBand60m();
                break;
        }
        return step;
    }
    
    /**
     * Get the inverse location bounds
     * @return ulx, uly, lrx, lry (in referential unit)
     */
    public double[] getInverseLocBound()
    {
        double[] bb = {this.ul_x, this.ul_y, this.lr_x, this.lr_y};
        return bb;
    }

    /** 
     * Get the inverse location referential
     * @return the inverse location referential
     */
    public String getInverseLocReferential()
    {
        return this.referential;
    }

    /**
     * Get the inverse location output folder
     * @return the inverse location output folder
     */
    public String getInverseLocOutputFolder()
    {
        return this.outputFolder;
    }

    /**
     * Get boolean if shifts for INS-RAW are defined
     * @return boolean if shifts for INS-RAW are defined
     */
    public boolean getIgnoreInsRawShifts()
    {
       return this.ignoreInsRawShifts;
    }

    /**
     * Export all information used (from config) in a new json object
     * @return jsonobject
     * @throws Sen2VMException 
     * @throws JSONException 
     */
    public JSONObject createConfig() throws JSONException, Sen2VMException
    {
        JSONObject objJson = new JSONObject();

        // add info from config parameters
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, this.getDatastripFilePath());
        objJson.put(ConfigJsonKeys.GIPP_FOLDER, this.getGippFolder());
        objJson.put(ConfigJsonKeys.GIPP_VERSION_CHECK, this.getGippVersionCheck());

        JSONObject demObject = new JSONObject();
        demObject.put(ConfigJsonKeys.DEM_PATH, this.getDem());
        demObject.put(ConfigJsonKeys.DEM_HAS_OVERLAPPPING_PIXEL, this.getDemHasOverlappingPixels());
        objJson.put(ConfigJsonKeys.DEM, demObject);

        objJson.put(ConfigJsonKeys.GEOID, this.getGeoid());
        objJson.put(ConfigJsonKeys.IERS, this.getIers());
        objJson.put(ConfigJsonKeys.OPERATION, this.getOperation());
        objJson.put(ConfigJsonKeys.DEACTIVATE_AVAILABLE_REFINING, this.getDeactivateRefining());
        objJson.put(ConfigJsonKeys.DEACTIVATE_INS_RAW_SHIFT, this.getIgnoreInsRawShifts());

        JSONObject steps = new JSONObject();
        steps.put(ConfigJsonKeys.STEP_10M_BANDS, this.getStepFromBandInfo(BandInfo.getBandInfoFromNameWithB("B02")));
        steps.put(ConfigJsonKeys.STEP_20M_BANDS, this.getStepFromBandInfo(BandInfo.getBandInfoFromNameWithB("B05")));
        steps.put(ConfigJsonKeys.STEP_60M_BANDS, this.getStepFromBandInfo(BandInfo.getBandInfoFromNameWithB("B01")));
        objJson.put(ConfigJsonKeys.STEPS, steps);

        if (this.getOperation().equals(Sen2VMConstants.DIRECT))
        {
            objJson.put(ConfigJsonKeys.EXPORT_ALT, this.getExportAlt());
        }
        else
        {
            JSONObject inverse = new JSONObject();
            inverse.put(ConfigJsonKeys.INVERSE_ULX, this.getInverseLocBound()[0]);
            inverse.put(ConfigJsonKeys.INVERSE_ULY, this.getInverseLocBound()[1]);
            inverse.put(ConfigJsonKeys.INVERSE_LRX, this.getInverseLocBound()[2]);
            inverse.put(ConfigJsonKeys.INVERSE_LRY, this.getInverseLocBound()[3]);
            inverse.put(ConfigJsonKeys.INVERSE_REFERENTIAL, this.getInverseLocReferential());
            inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, this.getInverseLocOutputFolder());
            objJson.put(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO, inverse);
        }

        return objJson;
    }
}
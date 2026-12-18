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

package esa.sen2vm;

import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.io.File;
import java.nio.file.Files;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import java.nio.file.Path;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import esa.sen2vm.input.Configuration.ConfigJsonKeys;
import esa.sen2vm.input.Params.ParamsJsonKeys;

public class Config
{
    protected enum TDS
    {
        TDS1("src/test/resources/tests/input/TDS1/L1B_all/"),
        TDS2("src/test/resources/tests/input/TDS2-INS-RAW/S2A_OPER_PRD_MSIL1B_PDMC_20251216T084518_R097_V20251215T153343_20251215T153354.SAFE/");

        private final String path;

        TDS(String path){
            this.path = path;
        }

        public String getPath(){
            return this.path;
        }
    }

    private static final double THRESHOLD_DIR = 1e-9;
    private static final double THRESHOLD_INV = 1e-8;

    public static String config(String filePath, String l1b_product, double stepBand10m, String operation, boolean refining) throws FileNotFoundException,
            IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);
        objJson.put(ConfigJsonKeys.OPERATION, operation);
        objJson.put(ConfigJsonKeys.DEACTIVATE_AVAILABLE_REFINING, refining);

        JSONObject steps = (JSONObject) objJson.get(ConfigJsonKeys.STEPS);
        steps.put(ConfigJsonKeys.STEP_10M_BANDS, stepBand10m);
        steps.put(ConfigJsonKeys.STEP_20M_BANDS, stepBand10m / 2);
        steps.put(ConfigJsonKeys.STEP_60M_BANDS, stepBand10m / 6);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig); //overwrites the content of file
        writer.write(objJson.toString());
        writer.flush();
        writer.close();

        return outputConfig;
    }

    public static String configRawShifts(String filePath, String l1b_product,
        double stepBand10m, String operation, boolean refining,
        boolean deactivateRawShift ) throws FileNotFoundException,
            IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);
        objJson.put(ConfigJsonKeys.OPERATION, operation);
        objJson.put(ConfigJsonKeys.DEACTIVATE_AVAILABLE_REFINING, refining);
        objJson.put(ConfigJsonKeys.DEACTIVATE_INS_RAW_SHIFT, deactivateRawShift);

        JSONObject steps = (JSONObject) objJson.get(ConfigJsonKeys.STEPS);
        steps.put(ConfigJsonKeys.STEP_10M_BANDS, stepBand10m);
        steps.put(ConfigJsonKeys.STEP_20M_BANDS, stepBand10m / 2);
        steps.put(ConfigJsonKeys.STEP_60M_BANDS, stepBand10m / 6);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig); //overwrites the content of file
        writer.write(objJson.toString());
        writer.flush();
        writer.close();

        return outputConfig;
    }

    /**
     * Configuration of a test with a new or no iers
     *
     */
    public static String configIERS(String filePath, String l1b_product, String iers) throws FileNotFoundException,
            IOException, ParseException
    {

        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);
        if (iers == null)
        {
            objJson.remove(ConfigJsonKeys.IERS);
        } else {
            objJson.put(ConfigJsonKeys.IERS, iers);
        }

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;

    }

    public static String configInverseBB(String filePath, double ul_y, double ul_x, double lr_y, double lr_x,
                                        String referential, String l1b_product)
        throws FileNotFoundException, IOException, ParseException
    {

        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_ULX, ul_x);
        inverse.put(ConfigJsonKeys.INVERSE_ULY, ul_y);
        inverse.put(ConfigJsonKeys.INVERSE_LRX, lr_x);
        inverse.put(ConfigJsonKeys.INVERSE_LRY, lr_y);
        inverse.put(ConfigJsonKeys.INVERSE_REFERENTIAL, referential);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;
    }

    public static String configInverseBBwithStepBand10m(String filePath, double ul_y, double ul_x, double lr_y, double lr_x,
                                        double stepBand10m, String referential, String l1b_product)
        throws FileNotFoundException, IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_ULX, ul_x);
        inverse.put(ConfigJsonKeys.INVERSE_ULY, ul_y);
        inverse.put(ConfigJsonKeys.INVERSE_LRX, lr_x);
        inverse.put(ConfigJsonKeys.INVERSE_LRY, lr_y);
        inverse.put(ConfigJsonKeys.INVERSE_REFERENTIAL, referential);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        JSONObject steps = (JSONObject) objJson.get(ConfigJsonKeys.STEPS);
        steps.put(ConfigJsonKeys.STEP_10M_BANDS, stepBand10m);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;
    }

    public static String changeDem(String filePath, String demPath, boolean demOverlappingPixel, String l1b_product)
            throws FileNotFoundException, IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);
        JSONObject demJson = (JSONObject) objJson.get(ConfigJsonKeys.DEM);
        demJson.put(ConfigJsonKeys.DEM_PATH, demPath);
        demJson.put(ConfigJsonKeys.DEM_HAS_OVERLAPPPING_PIXEL, demOverlappingPixel);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;
    }

    public static String configAutoGippSelection(String filePath, String gippPath, boolean autoGippSelection, String l1b_product)
        throws FileNotFoundException, IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.GIPP_FOLDER, gippPath);
        objJson.put(ConfigJsonKeys.GIPP_VERSION_CHECK, autoGippSelection);
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;
    }

    public static String configAutoGippSelectionWithRawShift(String filePath, String gippPath,
         boolean autoGippSelection, String l1b_product, boolean deactivateRawShift)
        throws FileNotFoundException, IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ConfigJsonKeys.GIPP_FOLDER, gippPath);
        objJson.put(ConfigJsonKeys.GIPP_VERSION_CHECK, autoGippSelection);
        objJson.put(ConfigJsonKeys.L1B_PRODUCT, l1b_product);
        objJson.put(ConfigJsonKeys.DEACTIVATE_INS_RAW_SHIFT, deactivateRawShift);

        JSONObject inverse = (JSONObject) objJson.get(ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
        inverse.put(ConfigJsonKeys.INVERSE_OUTPUT_FOLDER, l1b_product);

        String outputConfig = l1b_product + "/configuration.json";
        FileWriter writer = new FileWriter(outputConfig, false);
        writer.write(obj.toString());
        writer.close();

        return outputConfig;
    }

    public static boolean deleteDirectory(File directory) {
        File[] listOfFiles = directory.listFiles();
        if (listOfFiles != null) {
            for (File file : listOfFiles) {
                deleteDirectory(file);
            }
        }
        return directory.delete();
    }

    public static String createTestDir(TDS inputTDS, String nameTest, String type) throws IOException
    {
        String outputDir = "src/test/resources/tests/output/" + nameTest;
        File outputDirFile = new File(outputDir);
        if(outputDirFile.exists()) {
            deleteDirectory(outputDirFile);
        }
        copyFolder(new File(inputTDS.getPath()), new File(outputDir), true);
        return outputDir;
    }

    public static String changeParams(String filePath, String[] detectors, String[] bands, String outputDir)
        throws FileNotFoundException, IOException, ParseException
    {
        JSONParser parser = new JSONParser();
        Object obj = parser.parse(new FileReader(filePath));

        JSONArray detectorsJsonArray = new JSONArray();
        for (String det : detectors)
        {
          detectorsJsonArray.add(det);
        }

        JSONArray bandsJsonArray = new JSONArray();
        for (String band : bands)
        {
          bandsJsonArray.add(band);
        }

        JSONObject objJson = (JSONObject) obj;
        objJson.put(ParamsJsonKeys.DETECTORS_LIST,detectorsJsonArray);
        objJson.put(ParamsJsonKeys.BANDS_LIST, bandsJsonArray);

        String outputParam = outputDir + "/params.json";
        FileWriter writer = new FileWriter(outputParam, false);
        writer.write(obj.toString());
        writer.close();

        return outputParam;
    }

    public static void copyFolder(File src, File dest, boolean copy) throws IOException
    {
        if(src.isDirectory())
        {
            dest.getParentFile().mkdirs();

            if(!dest.exists())
            {
                dest.mkdir();
            }

            String files[] = src.list();

            for (String file : files)
            {
                File srcFile = new File(src, file);
                File destFile = new File(dest, file);

                copyFolder(srcFile,destFile, copy);
            }
        }
        else
        {
            if (copy)
            {
                Files.copy(src.toPath(), dest.toPath(), REPLACE_EXISTING);
            }
            else
            {
                Path records = src.toPath();
                Path recordsLink = dest.toPath();
            }
        }
    }
}
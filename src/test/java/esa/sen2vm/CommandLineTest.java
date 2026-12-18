/** Copyright 2024-2026, CS GROUP, https://www.cs-soprasteria.com/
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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import javax.xml.bind.JAXBException;

import esa.sen2vm.enums.BandInfo;
import esa.sen2vm.enums.DetectorInfo;
import esa.sen2vm.exception.Sen2VMException;
import esa.sen2vm.utils.Sen2VMConstants;
import esa.sen2vm.input.Configuration;
import esa.sen2vm.input.Configuration.ConfigJsonKeys;
import esa.sen2vm.input.InputFileManager;
import esa.sen2vm.input.Params;
import esa.sen2vm.input.datastrip.DataStripManager;
import esa.sen2vm.output.OutputFileManager;

public class CommandLineTest {
    
    //Test copied from src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc
    @Test
    void testDirectLocCommandLine()
    {
        assertDoesNotThrow(() -> {
            String nameTest = "testDirectLocCommandLine";
            String outputDir = Config.createTestDir(Config.TDS.TDS1, nameTest, Sen2VMConstants.DIRECT);


            // Values comming from input of src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc:
            //              src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json
            //                   l1b_product cis "src/test/resources/tests/input/TDS1/L1B_all/"
            //                   autoGippDelection is  true
            boolean deactivateAvailableRefining =  false;
            String op = Sen2VMConstants.DIRECT;
            String gipp= "src/test/resources/tests/input/TDS1/inputs/GIPP/";
            String dem = "src/test/resources/DEM";
            String demOverlap = "tRue";
            String geoid = "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx";
            String iers = "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt";
            String alt= "true";

            String[] args = {
                "-op", op,
                "-l1b", outputDir,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "600", "300", "100",
                "-iers", iers,
                "-alt", alt,
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            Sen2VM.main(args);
            // It could be good to add a test to verify equality with run with configuration files
        
            String nameTest2 = "testDirectLocCommandLineArg2";
            String outputDir2 = Config.createTestDir(Config.TDS.TDS1, nameTest2, Sen2VMConstants.DIRECT);
            // Test without list of detectors and list of bands
            String[] args2 = {
                 "-op", op,
                "-l1b", outputDir2,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "600", "300", "100",
                "-iers", iers,
                "-alt", alt,
            };
            Sen2VM.main(args2);
            Utils.verifyDirectLoc(outputDir + "/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                                    iers,
                                    deactivateAvailableRefining,
                                    false,
                                    outputDir2,
                                    1e-15,
                                    true);

            String nameTest3 = "testDirectLocCommandLine3";
            String outputDir3 = Config.createTestDir(Config.TDS.TDS1, nameTest3, Sen2VMConstants.DIRECT);

            // Test without list of bands
            String[] args3 = {
                "-op", op,
                "-l1b", outputDir3,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "600", "300", "100",
                "-iers", iers,
                "-alt", alt,
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
            };
            Sen2VM.main(args3);
            Utils.verifyDirectLoc(outputDir + "/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                                    iers,
                                    deactivateAvailableRefining,
                                    false,
                                    outputDir3,
                                    1e-15,
                                    true);

            String nameTest4 = "testDirectLocCommandLine";
            String outputDir4 = Config.createTestDir(Config.TDS.TDS1, nameTest4, Sen2VMConstants.DIRECT);

            // Test without list of detectors
            String[] args4 = {
                "-op", op,
                "-l1b", outputDir4,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "600", "300", "100",
                "-iers", iers,
                "-alt", alt,
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            Sen2VM.main(args4);
            Utils.verifyDirectLoc(outputDir + "/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                                    iers,
                                    deactivateAvailableRefining,
                                    false,
                                    outputDir4,
                                    1e-15,
                                    true);

            // Test Dem Cache Size
            String nameTest5 = "testDirectLocCommandLineArg5";
            String outputDir5 = Config.createTestDir(Config.TDS.TDS1, nameTest5, Sen2VMConstants.DIRECT);
            // Test without list of detectors and list of bands
            String[] args5 = {
                 "-op", op,
                "-l1b", outputDir5,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "600", "300", "100",
                "-iers", iers,
                "-alt", alt,
                "-dcs", "8"
            };
            Sen2VM.main(args5);
            Utils.verifyDirectLoc(outputDir + "/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                                    iers,
                                    deactivateAvailableRefining,
                                    false,
                                    outputDir5,
                                    1e-15,
                                    true);
        });
    }

    @Test
    void testGridOverwritting()
    {
        String nameTest = "testDirectLocCommandLine";
        String outputDir = assertDoesNotThrow(() -> Config.createTestDir(Config.TDS.TDS1, nameTest, Sen2VMConstants.DIRECT));

        assertDoesNotThrow(() -> {
            // Run a first time
            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", outputDir,
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01",
                "-b", "B01",
            };
            Sen2VM.main(args);
            
            // Run a second time, overwritting files
            String[] args2 = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", outputDir,
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-go",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01",
                "-b", "B01",
            };
            Sen2VM.main(args2);
            // We could add verification of equallity with nominal run ?
        });

        Sen2VMException exception = assertThrows(Sen2VMException.class, () ->
        {
            // Run a third time without overwritting, it should fail
            String[] args3 = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", outputDir,
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01",
                "-b", "B01",
            };
            Sen2VM.main(args3);
        });
        assertTrue(exception.getMessage().contains("grid(s) already exist(s)"));
    }


    @Test
    void testWrongSchemas()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-c", "src/test/resources/params_base.json",
                "-p", "src/test/resources/params_base.json",
            };

            Sen2VM.main(args);
        });

        assertTrue(e.getMessage().contains("Validation schema has failed"));
    }

    @Test
    void testOnlyParamFile()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {

            String[] args = {
                "-p", "src/test/resources/params_base.json",
            };

            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("is present: the option -"));
    }

    @Test
    void testMissingL1B()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });

        assertTrue(e.getMessage().contains("Error in arguments provided"));
    }

    @Test
    void testTooManyDetectors()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12","13",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });

        assertTrue(e.getMessage().contains("Maximum number of detectors is 12"));
    }

    @Test
    void testTooManyBands()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12","B13",
            };
            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });

        assertTrue(e.getMessage().contains("Maximum number of bands is 13"));
    }

    @Test
    void testMissingStep()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {

            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("Error in arguments provided"));
    }

    @Test
    void testWrongOperation()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {

            String[] args = {
                "-op", "LocDirect",
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            
            // We expect an Issue as Operation is not allowed
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("is not allowed. Only direct or inverse are possible"));
    }

    @Test
    void testWrongDemOverlapping()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {

            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "Vrai",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };

            // We expect an Issue as dem_overlapping is wrong
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("Command line argument for dem_overlapping_pixels must be True of False"));
    }

    @Test
    void testWrongGEOID()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-op", Sen2VMConstants.DIRECT,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };
            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("check the GEOID data contains"));
    }

    @Test
    void testMissingInverseSection()
    {
        Sen2VMException e = assertThrows(Sen2VMException.class, () ->
        {

            String[] args = {
                "-op", Sen2VMConstants.INVERSE,
                "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
                "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
                "-dem", "src/test/resources/DEM",
                "-do", "tRue",
                "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
                "-steps", "600", "300", "100",
                "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                "-alt", "true",
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };

            // We expect an Issue as mandatory argument is missing
            Sen2VM.main(args);
        });
        assertTrue(e.getMessage().contains("Some mandatory options are missing for Inverse Location process"));
    }

    // Test copy/paste from src/test/java/esa/sen2vm/Sen2VMInverseTest.java#testInverseLoc
    @Test
    void testCommandLineInverseLoc()
    {
        assertDoesNotThrow(() ->
        {
            String nameTest = "testCommandLineInverseLoc";
            String outputDir = Config.createTestDir(Config.TDS.TDS1, nameTest, Sen2VMConstants.INVERSE);

            File outputInverseDir = new File(new File(outputDir).getParentFile().toString() + "testCommandLineInverseLoc_InverseGrids");
            if(!outputInverseDir.exists())
            {
                outputInverseDir.mkdir();
            }

            // Values comming from input of src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc:
            //              src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json
            //                   l1b_product is "src/test/resources/tests/input/TDS1/L1B_all/"
            //                   autoGippDelection is false
            //                   deactivateAvailableRefining is false
            String op = Sen2VMConstants.INVERSE;
            String gipp= "src/test/resources/tests/input/TDS1/inputs/GIPP/";
            String dem = "src/test/resources/DEM";
            String demOverlap = "tRue";
            String geoid = "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx";
            String iers = "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt";
            String alt= "true";

            String[] args = {
                "-op", op,
                "-l1b", outputDir,
                "-gipp", gipp,
                "-dem", dem,
                "-do", demOverlap,
                "-geoid", geoid,
                "-steps", "6000", "3000", "1000",
                "-iers", iers,
                "-alt", alt,
                "-go",
                "-ulx", "199980.0",
                "-uly", "3700020.0",
                "-lrx", "309780.0",
                "-lry", "3590220.0",
                "-ref", "EPSG:32628",
                "-output_folder", outputInverseDir.getAbsolutePath(),
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };

            Sen2VM.main(args);
            // It could be good to compare to original run instead of reference
            Utils.verifyInverseLoc("src/test/resources/tests/output/testCommandLineInverseLoc/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                                    iers,
                                    false,
                                    false,
                                    outputInverseDir.getAbsolutePath(),
                                    "src/test/resources/tests/ref" + "/" + "testInverseLoc",
                                    9.7e-1,
                                true);

        });
    }

    @Test
    void testMissingSchema()
    {
        ClassLoader originalClassLoader = Thread.currentThread().getContextClassLoader();

        try 
        {
            ClassLoader mockClassLoader = new ClassLoader(originalClassLoader)
            {
                @Override
                public InputStream getResourceAsStream(String name)
                {
                    if (Sen2VMConstants.JSON_SCHEMA_PARAMS.equals(name))
                    {
                        return null;
                    }
                    return super.getResourceAsStream(name);
                }
            };

            Thread.currentThread().setContextClassLoader(mockClassLoader);

            Sen2VMException exception = assertThrows(Sen2VMException.class, () -> {new Params("dummy.json");} );
            assertEquals("Impossible to find the JSON schema for parameters file: " + Sen2VMConstants.JSON_SCHEMA_PARAMS, exception.getMessage());
        } finally
        {
            Thread.currentThread().setContextClassLoader(originalClassLoader);
        }
    }

    @Test
    void testWrongParamsSchema()
    {
        Sen2VMException exception = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-c", "src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json",
                "-p", "src/test/resources/params_wrong_schema.json",
            };
            Sen2VM.main(args);
        });

        assertTrue(exception.getMessage().contains("Validation schema has failed for:"));
    }

    @Test
    void testMissingInverseLoc()
    {
        Sen2VMException exception = assertThrows(Sen2VMException.class, () ->
        {
            String[] args = {
                "-c", "src/test/resources/configuration_missing_inverse.json",
                "-p", "src/test/resources/params.json",
            };
            Sen2VM.main(args);
        });

        assertEquals("Error inverse_location_additional_info parameter initialization is required when using inverse operation", exception.getMessage());
    }

    @Test
    void testGridAndCache()
    {
        assertDoesNotThrow( () ->
        {
            //First reference run
            String outputDir = Config.createTestDir(Config.TDS.TDS1, "testGridAndCache_Ref", Sen2VMConstants.DIRECT);
            String config = Config.config("src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json",
                                            outputDir, 600, Sen2VMConstants.DIRECT, false);
            String[] args = {
                "-c", config,
                "-p", "src/test/resources/params.json",
            };
            Sen2VM.main(args);

            // Second run should not raise any exception and should be equal to first run
            String outputDir2 = Config.createTestDir(Config.TDS.TDS1, "testGridAndCache_Run", Sen2VMConstants.DIRECT);
            String config2 = Config.config("src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json",
                                            outputDir2, 600, Sen2VMConstants.DIRECT, false);
            String[] args2 = {
                "-c", config2,
                "-p", "src/test/resources/params_grid_and_cache.json",
            };
            Sen2VM.main(args2);

            Utils.verifyDirectLoc(config, outputDir2);
        });
    }

    @Test
    void testExtractDirectoryFromJar() throws IOException
    {
        Path tempDir = Files.createTempDirectory("sen2vm-test");
        Path jarPath = tempDir.resolve("test.jar");
        Path targetDir = tempDir.resolve("output");

        // Create test JAR
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath)))
        {
            JarEntry entry = new JarEntry("orekit-data/test.txt");
            jos.putNextEntry(entry);
            jos.write("Test content".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        // Extract
        DataStripManager.extractDirectoryFromJar(jarPath.toUri(),
        "orekit-data/" , targetDir.toString());

        // Verify
        Path extractedFile = targetDir.resolve("test.txt");

        assertTrue(Files.exists(extractedFile));
        assertEquals("Test content",
            new String(Files.readAllBytes(extractedFile), StandardCharsets.UTF_8)
        );
    }

    @Test
    void testExtractDirectoryFromJarZipSlip() throws IOException
    {
        Path tempDir = Files.createTempDirectory("sen2vm-test");
        Path jarPath = tempDir.resolve("malicious.jar");
        Path targetDir = tempDir.resolve("output");

        // Create malicious JAR
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath)))
        {
            JarEntry entry = new JarEntry("orekit-data/../../evil.txt");
            jos.putNextEntry(entry);
            jos.write("Malicious content".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        // Verify extraction is rejected
        assertThrows(IOException.class,
            ()  -> DataStripManager.extractDirectoryFromJar(jarPath.toUri(),
        "orekit-data" , targetDir.toString())
        );

        // Verify no file was created outside of target
        assertFalse(Files.exists(tempDir.resolve("evil.txt")));
    }

    @Test
    void testExtractDirectoryFromJarIOException(@TempDir Path tempDir) throws IOException
    {
        // Create a valid JAR
        Path jarPath = tempDir.resolve("test.jar");
        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath)))
        {
            JarEntry entry = new JarEntry("orekit-data/test.txt");

            jos.putNextEntry(entry);
            jos.write("Test content".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        // Create a file where a directory is expected
        Path targetDir = tempDir.resolve("output");
        Files.write(targetDir, "blocking file".getBytes(StandardCharsets.UTF_8));

        // Extraction should fail
        IOException exception = assertThrows(
            IOException.class,
            () ->  DataStripManager.extractDirectoryFromJar(
                jarPath.toUri(),
                "orekit-data/",
                targetDir.toString()
            ));
        assertInstanceOf(FileAlreadyExistsException.class, exception);
    }

    @Test
    void testLoadFileinvalidXML(@TempDir Path tempDir) throws IOException
    {
        Path invalidXML = tempDir.resolve("invalide.xml");

        Files.write(invalidXML, "This is not XML".getBytes(StandardCharsets.UTF_8));

        TestableDatastripManager manager = assertDoesNotThrow(
            () -> new TestableDatastripManager(
                "src/test/resources/tests/input/TDS1/L1B_all/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                 "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                 true,
                 false));

        Sen2VMException exception = assertThrows(
            Sen2VMException.class,
             () -> manager.loadFile(
                invalidXML.toString(),
            "",
        false));

        assertTrue(exception.getCause() instanceof JAXBException);
    }

    @Test
    void testInitOrekitRessourcesMissingDirectory(@TempDir Path tempDir) throws Sen2VMException
    {
        Path missingDir = tempDir.resolve("nonexistant-orekit-data");

        assertFalse(Files.exists(missingDir));

        DataStripManager manager = new DataStripManager(
                            "src/test/resources/tests/input/TDS1/L1B_all/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                 "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                 true,
                 false);

        Sen2VMException exception = assertThrows(
            Sen2VMException.class,
            () -> manager.initOrekitRessources(
                missingDir.toString(),
                "",
                 null)
            );

        assertTrue(exception.getCause().getMessage().contains("Orekit-data dir not found"));
    }

    private static class TestableDatastripManager extends DataStripManager
    {
        public TestableDatastripManager(String dsFilePath, String iersFilePath,
                            Boolean activateAvailableRefining, Boolean deactivateRawShift) throws Sen2VMException
        {
            super(dsFilePath, iersFilePath, activateAvailableRefining,  deactivateRawShift);
        }

        public void initializeOrekitDataForTest(Path path, URI uri) throws IOException
        {
            super.initializeOrekitData(path, uri);
        }

        @Override
        public void loadFile (String dsFilePath, String iersFilePath,
                            boolean activateAvailableRefining) throws Sen2VMException
        {
            super.loadFile(dsFilePath, iersFilePath, activateAvailableRefining);
        }
    }

    @Test
    void testInitializeOrekitDataExistingDirectory(@TempDir Path tempDir) throws IOException
    {
        Path orekitDataPath = tempDir.resolve("orekit-data");

        Files.createDirectories(orekitDataPath);

        TestableDatastripManager manager = assertDoesNotThrow(
            () -> new TestableDatastripManager(
                "src/test/resources/tests/input/TDS1/L1B_all/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                 "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                 true,
                 false));

        assertDoesNotThrow(() -> manager.initializeOrekitDataForTest(
                                                    orekitDataPath,
                                                    URI.create("file:///nonexistatn.jar"))
        );
        
        assertTrue(Files.isDirectory(orekitDataPath));
    }

    @Test
    void testInitializeOrekitDataMissingDirectory(@TempDir Path tempDir) throws IOException
    {
        Path jarPath = tempDir.resolve("test.jar");
        Path orekitDataPath = tempDir.resolve("orekit-data");

        try (JarOutputStream jos = new JarOutputStream(
            Files.newOutputStream(jarPath)
        ))
        {
            JarEntry entry = new JarEntry(Sen2VMConstants.OREKIT_DATA_DIR_IN_JAR + "test.txt");

            jos.putNextEntry(entry);
            jos.write("test".getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
        }

        assertFalse(Files.exists(orekitDataPath));

        TestableDatastripManager manager = assertDoesNotThrow(
            () -> new TestableDatastripManager(
                "src/test/resources/tests/input/TDS1/L1B_all/DATASTRIP/S2A_OPER_MSI_L1B_DS_DPRM_20140630T140000_S20200816T120220_N05.00/S2A_OPER_MTD_L1B_DS_DPRM_20140630T140000_S20200816T120220.xml",
                 "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
                 true,
                 false));

        assertDoesNotThrow( () -> manager.initializeOrekitDataForTest(orekitDataPath, jarPath.toUri()));

        assertTrue(Files.exists(orekitDataPath.resolve("test.txt")));
    }

    // Force all fields of the schemas as mandatory to check that full config is exported
    private static void makeAllFieldsRequired(JSONObject schema)
    {
        if (!"object".equals(schema.optString("type")))
        {
            return;
        }

        JSONObject properties = schema.optJSONObject("properties");

        if (properties == null)
        {
            return;
        }

        JSONArray required = new JSONArray();

        for(String key : properties.keySet())
        {
            // Make property mandatory
            required.put(key);

            // Process nested objects
            JSONObject propertySchema = properties.getJSONObject(key);

            makeAllFieldsRequired(propertySchema);
        }

        schema.put("required", required);
    }

    private static void removeRequired(JSONArray required, String field)
    {
        for (int i = 0; i < required.length(); i++)
        {
            if (field.equals((required.getString(i))))
            {
                required.remove(i);
                break;
            }
        }
    }

    @Test
    void testWriteInfoJsonSchema(@TempDir Path tempDir) throws Exception
    {
        Configuration config = new Configuration("src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json");
        Params params = new Params("src/test/resources/params.json");

        List<BandInfo> bands = Sen2VM.readBands(params);
        List<DetectorInfo> detectors = Sen2VM.readDetectors(params);

        OutputFileManager outputManager = new OutputFileManager();

        // Generate JSON file
        outputManager.writeInfoJson(
            config,
            params,
            bands,
            detectors,
            tempDir.toString());

        // Find generated JSON files
        File[] jsonConfigFiles = tempDir.toFile().listFiles(
            (dir,name) -> name.startsWith("configuration_")
                            && name.endsWith(".json")
        );
        assertNotNull(jsonConfigFiles);
        assertEquals(1, jsonConfigFiles.length);

        // Find generated JSON file
        File[] jsonParamsFiles = tempDir.toFile().listFiles(
            (dir,name) -> name.startsWith("params_")
                            && name.endsWith(".json")
        );
        assertNotNull(jsonParamsFiles);
        assertEquals(1, jsonParamsFiles.length);

        
        // Load JSON Schema
        try (InputStream configStream = getClass().getResourceAsStream("/schema_config.json");
            InputStream paramsStream = getClass().getResourceAsStream("/schema_params.json"))
        {
            assertNotNull(configStream);
            assertNotNull(paramsStream);


            JSONObject configSchema = new JSONObject(new JSONTokener(configStream));
            JSONObject paramsSchema = new JSONObject(new JSONTokener(paramsStream));

            makeAllFieldsRequired(paramsSchema);
            makeAllFieldsRequired(configSchema);
            JSONArray configRequired = configSchema.getJSONArray("required");
            if (Sen2VMConstants.DIRECT.equals(config.getOperation()))
            {
                removeRequired(configRequired, ConfigJsonKeys.INVERSE_LOC_ADDITIONAL_INFO);
            }
            else
            {
                removeRequired(configRequired,ConfigJsonKeys.EXPORT_ALT);
            }

            try (InputStream configSchemaStream = new ByteArrayInputStream(configSchema.toString().getBytes(StandardCharsets.UTF_8)))
            {
                InputFileManager inputManager = new InputFileManager();

                assertDoesNotThrow(() ->
                    inputManager.checkSchema(jsonConfigFiles[0].getAbsolutePath(),
                    configSchemaStream)
                );
            }

            try (InputStream paramsSchemaStream = new ByteArrayInputStream(paramsSchema.toString().getBytes(StandardCharsets.UTF_8)))
            {
                InputFileManager inputManager = new InputFileManager();

                assertDoesNotThrow(() ->
                    inputManager.checkSchema(jsonParamsFiles[0].getAbsolutePath(),
                    paramsSchemaStream)
                );
            }
        }
    }

    @Test
    void testWriteInfoJsonExistingFiles(@TempDir Path tempDir) throws Exception
    {
        Configuration config = new Configuration("src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json");
        Params params = new Params("src/test/resources/params.json");

        List<BandInfo> bands = Sen2VM.readBands(params);
        List<DetectorInfo> detectors = Sen2VM.readDetectors(params);

        OutputFileManager outputManager = new OutputFileManager();

        // First execution
        outputManager.writeInfoJson(config,params,bands,detectors,tempDir.toString());

        // Second execution
        outputManager.writeInfoJson(config,params,bands,detectors,tempDir.toString());

        // Find generated JSON files
        File[] jsonConfigFiles = tempDir.toFile().listFiles(
            (dir,name) -> name.startsWith("configuration_")
                            && name.endsWith(".json")
        );
        File[] jsonParamsFiles = tempDir.toFile().listFiles(
            (dir,name) -> name.startsWith("params_")
                            && name.endsWith(".json")
        );

        assertNotNull(jsonConfigFiles);
        assertNotNull(jsonParamsFiles);
        assertEquals(2, jsonConfigFiles.length);
        assertEquals(2, jsonParamsFiles.length);

        for (File configFile : jsonConfigFiles)
        {
            String suffix = configFile.getName().substring("configuration_".length());

            Path correspondingParams = tempDir.resolve("params_" + suffix);

            assertTrue(Files.exists(correspondingParams), "Missing corresponding params file for " + configFile.getName());
        }
    }

    @Test
    void testGetAvailabeFileNames(@TempDir Path tempDir) throws IOException
    {
        String date = "20270325T030303";

        // Force first collision
        Files.createFile(Paths.get(OutputFileManager.getAvailableFileNames(tempDir.toString(),date)[0]));

        // Force second collision
        Files.createFile(Paths.get(OutputFileManager.getAvailableFileNames(tempDir.toString(),date)[0]));

        // Force first collision
        String[] outputnames = OutputFileManager.getAvailableFileNames(tempDir.toString(),date);

        assertEquals(tempDir.resolve("configuration_" + date + "_2.json").toString(),
         outputnames[0]);

        assertEquals(tempDir.resolve("params_" + date + "_2.json").toString(),
         outputnames[1]);

    }
}

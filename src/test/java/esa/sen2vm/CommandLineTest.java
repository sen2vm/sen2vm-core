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

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

import java.util.logging.Logger;

import esa.sen2vm.exception.Sen2VMException;

public class CommandLineTest {
    
    private static final Logger LOGGER = Logger.getLogger(Sen2VMDirectTest.class.getName());

    // String configTmpDirectTDS1 = "src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json";
    // String configTmpDirectTDS1ShiftRaw = "src/test/resources/tests/input/TDS1/configuration_TDS1_direct_shift_raw.json";
    // String configTmpDirectTDS2 = "src/test/resources/tests/input/TDS2-INS-RAW/configuration_TDS2_direct.json";
    // String configTmpDirectTDS2NoShift = "src/test/resources/tests/input/TDS2-INS-RAW/configuration_TDS2_direct_no_shift.json";
    // String paramTmp = "src/test/resources/params_base.json";

    //Test copied from src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc
    @Test
    void testDirectLocCommandLine()
    {
        try
        {
            String nameTest = "testDirectLocCommandLine";
            String outputDir = Config.createTestDir(Config.TDS.TDS1, nameTest, "direct");


            // Value comming from input of src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc:
            //              src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json
            String l1b_product = "src/test/resources/tests/input/TDS1/L1B_all/";
            boolean autoGippDelection =  true;
            boolean deactivateAvailableRefining =  false;
            String op = "direct";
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
            // TODO, Verify Equallity with nominal run
            // LOGGER.warning("Threshold released at: " + THRESHOLD_DIR_HIGH); // https://github.com/sen2vm/sen2vm-core/issues/15
            // Utils.verifyDirectLoc(config, refDir + "/" + nameTest, THRESHOLD_DIR_HIGH);
        
            String nameTest2 = "testDirectLocCommandLineArg2";
            String outputDir2 = Config.createTestDir(Config.TDS.TDS1, nameTest2, "direct");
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
            String outputDir3 = Config.createTestDir(Config.TDS.TDS1, nameTest3, "direct");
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
            String outputDir4 = Config.createTestDir(Config.TDS.TDS1, nameTest4, "direct");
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

        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testGridOverwritting()
    {
        try
        {
            String nameTest = "testDirectLocCommandLine";
            String outputDir = Config.createTestDir(Config.TDS.TDS1, nameTest, "direct");

            // Run a first time
            String[] args = {
                "-op", "direct",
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
                "-op", "direct",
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
            // TODO, Verify Equallity with nominal run ?

            // Run a third time without overwritting, it should fail
            String[] args3 = {
                "-op", "direct",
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
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            assert(e.getMessage().contains("grid(s) already exist(s)"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }


    @Test
    void testWrongSchemas()
    {
        try
        {
            String[] args = {
                "-c", "src/test/resources/params_base.json",
                "-p", "src/test/resources/params_base.json",
            };

            Sen2VM.main(args);
            // We expect an Issue as Schemas are NOK
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as Schemas are NOK");
            e.printStackTrace();
            assert(e.getMessage().contains("Validation schema has failed"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testOnlyParamFile()
    {
        try
        {

            String[] args = {
                "-p", "src/test/resources/params_base.json",
            };

            Sen2VM.main(args);
            // We expect an Issue as mandatory argument is missing
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as mandatory argument is missing");
            e.printStackTrace();
            assert(e.getMessage().contains("is present: the option -"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testMissingL1B()
    {
        try
        {
            String[] args = {
                "-op", "direct",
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

            Sen2VM.main(args);
            // We expect an Issue as mandatory argument is missing
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as mandatory argument is missing");
            e.printStackTrace();
            assert(e.getMessage().contains("Error in arguments provided"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testMissingStep()
    {
        try
        {

            String[] args = {
                "-op", "direct",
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

            Sen2VM.main(args);
            // We expect an Issue as mandatory argument is missing
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as mandatory argument is missing");
            e.printStackTrace();
            assert(e.getMessage().contains("Error in arguments provided"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testWrongOperation()
    {
        try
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

            Sen2VM.main(args);
            // We expect an Issue as Operation is not allowed
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as Operation is not allowed");
            e.printStackTrace();
            assert(e.getMessage().contains("is not allowed. Only direct or inverse are possible"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testWrongDemOverlapping()
    {
        try
        {

            String[] args = {
                "-op", "direct",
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

            Sen2VM.main(args);
            // We expect an Issue as dem_overlapping is wrong
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as dem_overlapping is wrong");
            e.printStackTrace();
            assert(e.getMessage().contains("Command line argument for dem_overlapping_pixels must be True of False"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    @Test
    void testWrongGEOID()
    {
        try
        {
            String[] args = {
                "-op", "direct",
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

            Sen2VM.main(args);
            // We expect an Issue as mandatory argument is missing
            fail("Test should have failed and were not supposed to come here");
        } catch (Sen2VMException e) {
            // We expect an Issue as mandatory argument is missing
            LOGGER.warning(e.getMessage());
            LOGGER.info("We expect an Issue as GEOID is wrong");
            e.printStackTrace();
            assert(e.getMessage().contains("check the GEOID data contains"));
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            fail(e.getMessage());
        }
    }

    // @Test
    // void testFailingTemplate()
    // {
    //     try
    //     {

    //         String[] args = {
    //             "-op", "direct",
    //             "-l1b", "src/test/resources/tests/input/TDS1/L1B_all/",
    //             "-gipp", "src/test/resources/tests/input/TDS1/inputs/GIPP/",
    //             "-dem", "src/test/resources/DEM",
    //             "-do", "tRue",
    //             "-geoid", "src/test/resources/DEM_GEOID/S2__OPER_DEM_GEOIDF_MPC__20200112T130120_S20190507T000000.gtx",
    //             "-steps", "600", "300", "100",
    //             "-iers", "src/test/resources/tests/input/TDS1/inputs/IERS/S2__OPER_AUX_UT1UTC_PDMC_20190725T000000_V20190726T000000_20200725T000000.txt",
    //             "-alt", "true",
    //             "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
    //             "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
    //         };

    //         Sen2VM.main(args);
    //         // We expect an Issue as mandatory argument is missing
    //         fail("Test should have failed and were not supposed to come here");
    //     } catch (Sen2VMException e) {
    //         // We expect an Issue as mandatory argument is missing
    //         LOGGER.warning(e.getMessage());
    //         LOGGER.info("We expect an Issue as mandatory argument is missing");
    //         e.printStackTrace();
    //         assert(e.getMessage().contains("Error in arguments provided"));
    //     } catch (Exception e) {
    //         LOGGER.warning(e.getMessage());
    //         e.printStackTrace();
    //         assert(false);
    //     }
    // }

    // TODO, Test inverse

    // TODO, failure and log of args for Inverse

}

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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    public void testDirectLocCommandLine()
    {
        try
        {
            String nameTest = "testDirectLocCommandLine";
            String outputDir = Config.createTestDir(Config.TDS.TDS1, nameTest, "direct");


            // Value comming from input of src/test/java/esa/sen2vm/Sen2VMDirectTest:testDirectLoc:
            //              src/test/resources/tests/input/TDS1/configuration_TDS1_direct.json
            String l1b_product = "src/test/resources/tests/input/TDS1/L1B_all/";
            boolean auto_gipp_selection =  true;
            boolean deactivate_available_refining =  false;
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
                "-d", "01","02","03","04","05","06","07","08","09","10","11","12",
                "-b", "B01","B02","B03","B04","B05","B06","B07","B08","B8A","B09","B10","B11","B12",
            };

            Sen2VM.main(args);
            // TODO, Verify Equallity with nominal run
            // LOGGER.warning("Threshold released at: " + THRESHOLD_DIR_HIGH); // https://github.com/sen2vm/sen2vm-core/issues/15
            // Utils.verifyDirectLoc(config, refDir + "/" + nameTest, THRESHOLD_DIR_HIGH);
        } catch (Sen2VMException e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            assert(false);
        } catch (Exception e) {
            LOGGER.warning(e.getMessage());
            e.printStackTrace();
            assert(false);
        }
    }

    // TODO, Test inverse

    // TODO, failure and log of args

}

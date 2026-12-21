// Adapted from Peanuts Native's DriverMatchJvmTest (GPL-3.0-or-later, see NOTICE.md): same cases, as JUnit.
package io.github.turnipdownloader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

public final class DriverMatchTest {

    private static TreeSet<String> set(String... f) { return new TreeSet<>(Arrays.asList(f)); }

    @Test public void fileNamesSayTheFamily() {
        // a file's own name: a family, Turnip's Gen8, a Snapdragon 8 Gen 2 build, a model with its A
        assertEquals("[8xx]", DriverMatch.families("turnip_a8xx").toString());
        assertEquals("[8xx]", DriverMatch.families("Turnip_Gen8_V39_Patched").toString());
        assertEquals("[7xx]", DriverMatch.families("turnip_Oct-12-2025_bbdd688_8g2_ui_glitch").toString());
        assertEquals("[7xx]", DriverMatch.families("turnip_Sep-09-2025_dcfa4fa_oneui7_8gen2").toString());
        assertEquals("[7xx]", DriverMatch.families("Balemuni_Apex_v2_ULTIMATE_SD8Gen2").toString());
        assertEquals("[8xx]", DriverMatch.families("a8xx_0x5_handle with an a830v2 descriptor").toString());
        assertEquals("[7xx]", DriverMatch.families("Adreno (TM) 740").toString());
    }

    @Test public void versionsAreNoGpu() {
        // driver versions, dates and commits are no GPU
        assertEquals("[]", DriverMatch.families("Turnip_v26.0.0_R8_Gmem").toString());
        assertEquals("[]", DriverMatch.families("Qualcomm_840_adpkg").toString());
        assertEquals("[]", DriverMatch.families("adreno-driver-842.8").toString());
        assertEquals("[]", DriverMatch.families("v891.14").toString());
        assertEquals("[]", DriverMatch.families("891.11").toString());
        assertEquals("[]", DriverMatch.families("turnip_mrpurple_T30-toasted.adpkg").toString());
    }

    @Test public void notesSayWhatAReleaseIsFor() {
        // notes: what a release says it is for, not a GPU mentioned in passing
        assertEquals("[7xx]", DriverMatch.noted("Qualcomm drivers v840 extracted from Meta Ray-Ban Glasses.\n\nNOTES\n\n- For a7xx. Maybe a6xx.").toString());
        assertEquals("[8xx]", DriverMatch.noted("Qualcomm Driver v891.14 for Adreno A8xx\nCredits to OnickerMeow").toString());
        assertEquals("[6xx, 7xx, 8xx]", DriverMatch.noted("• Turnip Driver Unified MrPurple\n• Unified: A6XX, A7XX, A8XX").toString());
        assertEquals("[]", DriverMatch.noted("a710 and 720 can use regular or Gmem. GameHub's 842.8 Adreno 8xx Driver").toString());
    }

    @Test public void releaseFiles() {
        // a release's files: the general build beside a named one claims nothing; else the release, its notes, the repository
        List<String> r8 = Arrays.asList("turnip_a8xx.zip", "Turnip_v26.0.0_R8.zip", "Turnip_v26.0.0_R8_Gmem.zip");
        String r8notes = "## The a8xx support included is **very** beta.\n- a710 and 720 can use regular or Gmem.";
        assertEquals("[8xx]", DriverMatch.forFile("turnip_a8xx.zip", r8, "v26.0.0 - Revision 8 + super beta 8xx support", r8notes, "K11MCH1/AdrenoToolsDrivers").toString());
        assertEquals("[]", DriverMatch.forFile("Turnip_v26.0.0_R8.zip", r8, "v26.0.0 - Revision 8 + super beta 8xx support", r8notes, "K11MCH1/AdrenoToolsDrivers").toString());
        assertEquals("[7xx]", DriverMatch.forFile("Qualcomm_840_adpkg.zip", List.of("Qualcomm_840_adpkg.zip"), "Qualcomm Driver v840", "- For a7xx. Maybe a6xx.", "K11MCH1/AdrenoToolsDrivers").toString());
        assertEquals("[8xx]", DriverMatch.forFile("adreno-driver-842.8.zip", List.of("adreno-driver-842.8.zip"), "842.8", "GameHub's 842.8 Adreno 8xx Driver", "crueter/GameHub-8Elite-Drivers").toString());
        assertEquals("[6xx, 7xx, 8xx]", DriverMatch.forFile("turnip_mrpurple_T30-toasted.adpkg.zip", List.of("turnip_mrpurple_T30-toasted.adpkg.zip"), "turnip_mrpurple_T30-toasted.adpkg",
                "• Unified: A6XX, A7XX, A8XX", "MrPurple666/purple-turnip").toString());
        assertEquals("[]", DriverMatch.forFile("mainline-turnip-V32.zip", List.of("mainline-turnip-sync-V32.zip", "mainline-turnip-V32.zip"), "Mainline Turnip v32",
                "Built from mesa-unified (turnip/gen8 branch).", "whitebelyash/freedreno_turnip-CI").toString());
    }

    @Test public void thisPhone() {
        assertEquals("7xx", DriverMatch.family("Adreno 740"));
        assertEquals("8xx", DriverMatch.family("Adreno (TM) 830"));
        assertEquals("mali", DriverMatch.family("Mali-G715"));
        assertEquals("mali", DriverMatch.family("Immortalis-G925"));
        assertEquals(null, DriverMatch.family(null));
        assertEquals("Adreno 7xx", DriverMatch.words(set("7xx")));
        assertEquals("Adreno 6xx, 7xx and 8xx", DriverMatch.words(set("6xx", "7xx", "8xx")));
        assertEquals("", DriverMatch.words(set()));
        assertTrue(DriverMatch.otherGpu(set("8xx"), "7xx"));
        assertFalse(DriverMatch.otherGpu(set("7xx", "8xx"), "7xx"));
        assertFalse(DriverMatch.otherGpu(set(), "7xx"));
        assertFalse(DriverMatch.otherGpu(set("8xx"), null));
    }

    @Test public void panvkIsForMali() {
        String panvk = "mali-panvk-27.0.0-devel-r10.zip";
        TreeSet<String> panvkFamilies = DriverMatch.forFile(panvk, List.of(panvk), "PanVK 1.6.0", "", "JimVulkan/mali-panvk");
        assertEquals("Mali and Immortalis", DriverMatch.words(panvkFamilies));
        assertTrue(DriverMatch.otherGpu(panvkFamilies, DriverMatch.family("Adreno 740")));
        assertFalse(DriverMatch.otherGpu(panvkFamilies, DriverMatch.family("Mali-G715")));
        String faux = "panvk_faux123_v1.1.8.adpkg.zip";
        assertEquals("[mali]", DriverMatch.forFile(faux, List.of(faux), "panvk_faux123 v1.1.8", "", "faux123/panvk-faux123-driver-rp4pro").toString());
        assertEquals("[mali]", DriverMatch.forFile("Mesa-PanVK-Android-v26.3.1-795ca7ff.adpkg.zip", List.of(), "Mesa PanVK panvk-kbase-v26.3.1", "", "zenithblue-oss/panvk-kbase-android").toString());
    }
}

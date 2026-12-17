package org.projectnativ.app;

import java.io.File;
import java.nio.file.*;
import java.util.*;

public class ProfileTest {
    public static void main(String[] args) throws Exception {
        Profile.Options opts = Profile.forPackage("local.nativ.pcsd00001");
        assert opts.aim && opts.arc && opts.hideMenu && !opts.swapLR;
        Profile.Options tk = Profile.forPackage("local.nativ.pcsh00110");
        assert tk != null && !tk.aim && tk.arc && !tk.hideMenu && tk.sustained && tk.swapLR && tk.refresh == 60 && "zh_hans".equals(tk.language);
        List<String> tkLow = Profile.make(Arrays.asList(), 0, "local.nativ.pcsh00110");
        assert tkLow.contains("render_scale = 1") && tkLow.contains("frame_rate = 30") && tkLow.contains("post_aa = 0") && tkLow.contains("sharpen = 0");
        List<String> tkPreset = Profile.make(Arrays.asList(), 1, "local.nativ.pcsh00110");
        assert tkPreset.contains("render_scale = 2") && tkPreset.contains("frame_rate = 60") && tkPreset.contains("post_aa = 0") && tkPreset.contains("sharpen = 0");
        List<String> tkHigh = Profile.make(Arrays.asList(), 2, "local.nativ.pcsh00110");
        assert tkHigh.contains("render_scale = 3") && tkHigh.contains("post_aa = 1") && tkHigh.contains("sharpen = 0.35");
        List<String> ucLow = Profile.make(Arrays.asList(), 0, "local.nativ.pcsd00001");
        assert ucLow.contains("render_scale = 2") && ucLow.contains("post_aa = 1") && ucLow.contains("sharpen = 0.35");
        List<String> ucPreset = Profile.make(Arrays.asList(), 1, "local.nativ.pcsd00001");
        assert ucPreset.contains("post_aa = 1") && ucPreset.contains("sharpen = 0.35");
        assert Profile.forPackage("local.nativ.other") == null;
        File dir = Files.createTempDirectory("nativ-test").toFile();
        assert Profile.stretch(dir) && Profile.selected(dir) == 0;
        for (boolean stretch : new boolean[]{true, false, true, false}) {
            Profile.setStretch(dir, stretch);
            for (int i = 0; i < 3; i++) {
                Profile.select(dir, i);
                assert Profile.selected(dir) == i;
                Path f = dir.toPath().resolve("tier" + i);
                List<String> base = Profile.make(Arrays.asList("gyro_aim = 0", "game_lang = en", "frame_rate = 20"), i);
                assert base.contains("render_scale = " + (i == 2 ? 3 : 2));
                assert base.contains("frame_rate = " + (i == 0 ? 30 : 60));
                assert base.contains("anisotropy = " + (i == 0 ? 2 : 8));
                assert base.contains("gyro_aim = 0");
                List<String> stale = new ArrayList<>(base);
                stale.add("aspect=stretch");
                stale.add("aspect = fill");
                Files.write(f, stale);
                Profile.applyAspect(dir, f.toFile(), opts);
                Profile.applyAspect(dir, f.toFile(), opts);
                base.add("aspect = " + (stretch ? "stretch" : "fit"));
                assert Files.readAllLines(f).equals(base);
                Files.delete(f);
            }
        }
        Files.write(dir.toPath().resolve("hq4-tier"), new byte[]{9});
        assert Profile.selected(dir) == 0;
        Files.delete(dir.toPath().resolve("hq4-tier"));
        Profile.setStretch(dir, true);
        Path tkp = dir.toPath().resolve("tk-profile.ini");
        Files.write(tkp, Arrays.asList("render_scale = 2", "touch_look = 0"));
        Profile.applyAspect(dir, tkp.toFile(), tk);
        Profile.applyAspect(dir, tkp.toFile(), tk);
        assert Files.readAllLines(tkp).equals(Arrays.asList("render_scale = 2", "touch_look = 0", "game_lang = zh_hans", "touch_panel_drag = 1", "touch_dpad = 1", "osb_dpad = 0", "aspect = stretch"));
        Files.delete(tkp);
        Files.delete(dir.toPath());
        System.out.println("12 profile switches passed");
    }
}

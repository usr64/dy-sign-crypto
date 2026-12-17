package com.ss.android.ugc.aweme.simradar.lancet;
import android.content.Intent;
import java.util.concurrent.ConcurrentHashMap;
public class AudioManagerLancet {
    public static ConcurrentHashMap currentMap = new ConcurrentHashMap();
    public static ConcurrentHashMap maxMap = new ConcurrentHashMap();
    public static ConcurrentHashMap minMap = new ConcurrentHashMap();
    public static boolean isCurrentVolumeValid = false;
    public static void dealWithVolumeChangedActionReceive(Intent intent) {}
}

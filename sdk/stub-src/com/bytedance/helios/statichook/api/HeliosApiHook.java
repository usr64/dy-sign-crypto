package com.bytedance.helios.statichook.api;
public class HeliosApiHook {
    public Result preInvoke(int i, String a, String b, Object o, Object[] args, String r, ExtraInfo e) { return new Result(); }
    public void postInvoke(int i, String a, String b, Object o, Object[] args, Object r, ExtraInfo e, boolean z) {}
}

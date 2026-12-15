package br.com.towerdemon;

public final class KeybindEntry {
    public int keyCode;
    public int slot;
    public int delaySeconds;
    public boolean returnToPrevious;
    public int returnDelaySeconds;
    public KeybindEntry() {}
    public KeybindEntry(int keyCode, int slot, int delaySeconds, boolean returnToPrevious, int returnDelaySeconds) {
        this.keyCode = keyCode; this.slot = slot; this.delaySeconds = delaySeconds;
        this.returnToPrevious = returnToPrevious; this.returnDelaySeconds = returnDelaySeconds;
    }
}

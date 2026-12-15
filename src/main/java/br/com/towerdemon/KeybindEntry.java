package br.com.towerdemon;

public final class KeybindEntry {
    public int keyCode;
    public int slot;
    public int secondSlot;
    public int delaySeconds;
    public boolean returnToPrevious;
    public int returnDelaySeconds;
    public KeybindEntry() {}
    public KeybindEntry(int keyCode, int slot, int secondSlot, int delaySeconds, boolean returnToPrevious, int returnDelaySeconds) {
        this.keyCode = keyCode; this.slot = slot; this.secondSlot = secondSlot; this.delaySeconds = delaySeconds;
        this.returnToPrevious = returnToPrevious; this.returnDelaySeconds = returnDelaySeconds;
    }
}

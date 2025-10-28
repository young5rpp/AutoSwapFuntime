package young5rp.util;

public class Config {
    private final String fromItem;
    private final String toItem;
    private final int keyCode;
    public Config(String fromItem, String toItem, int keyCode) {
        this.fromItem = fromItem;
        this.toItem = toItem;
        this.keyCode = keyCode;
    }
    public String getFromItem() {
        return fromItem;
    }
    public String getToItem() {
        return toItem;
    }
    public int getKeyCode() {
        return keyCode;
    }
}
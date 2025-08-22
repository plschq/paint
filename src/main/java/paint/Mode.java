package paint;


public final class Mode {
    public final int id;

    public static final Mode BRUSH = new Mode(0);
    public static final Mode LINE = new Mode(1);
    public static final Mode FILLED_RECTANGLE = new Mode(2);
    public static final Mode BORDERED_RECTANGLE = new Mode(3);
    public static final Mode FILLED_CIRCLE = new Mode(4);
    public static final Mode BORDERED_CIRCLE = new Mode(5);
    public static final Mode ERASER = new Mode(6);
    public static final Mode FILLED_ELLIPSE = new Mode(7);
    public static final Mode BORDERED_ELLIPSE = new Mode(8);


    private Mode(int id) {
        this.id = id;
    }


    public boolean isBrush() {return this.id == 0;}
    public boolean isLine() {return this.id == 1;}
    public boolean isFilledRectangle() {return this.id == 2;}
    public boolean isBorderedRectangle() {return this.id == 3;}
    public boolean isFilledCircle() {return this.id == 4;}
    public boolean isBorderedCircle() {return this.id == 5;}
    public boolean isEraser() {return this.id == 6;}
    public boolean isFilledEllipse() {return this.id == 7;}
    public boolean isBorderedEllipse() {return this.id == 8;}
}

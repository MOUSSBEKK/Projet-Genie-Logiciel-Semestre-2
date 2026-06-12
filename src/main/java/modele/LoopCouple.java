package modele;

public class LoopCouple {
    private int xLoop1;
    private int yLoop1;
    private int xLoop2;
    private int yLoop2;

    /**
     * Initialise un nouveaux couple.
     *
     * @param x1 Le x du premier looper du couple
     * @param y1 Le y du premier looper du couple.
     */
    public Grid() {
        this.xLoop1 = -1;
        this.yLoop1 = -1;
        this.xLoop2 = -1;
        this.yLoop2 = -1;
    }

    /**
     * Definie le x du looper 1
     * @param x Le x du looper 1.
     */
    public void setXloop1(int x){ this.xLoop1 = x;}

    /**
     * Definie le x du looper 2
     * @param x Le x du looper 2.
     */
    public void setXloop2(int x){ this.xLoop2 = x;}

    /**
     * Definie le y du looper 1
     * @param y Le y du looper 1.
     */
    public void setYloop1(int y){ this.yLoop1 = y;}

    /**
     * Definie le y du looper 2
     * @param y Le y du looper 2.
     */
    public void setYloop2(int y){ this.yLoop2 = y;}

    /**
     * @return Le x du looper 1.
     */
    public int getXloop1() { return this.xLoop1; }

    /**
     * @return Le y du looper 1.
     */
    public int getYloop1() { return this.yLoop1; }

    /**
     * @return Le x du looper 2.
     */
    public int getXloop2() { return this.xLoop2; }

    /**
     * @return Le y du looper 2.
     */
    public int getYloop2() { return this.yLoop2; }

}
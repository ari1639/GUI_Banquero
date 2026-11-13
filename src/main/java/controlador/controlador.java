
package controlador;
import UI.main_gui;
/**
 *
 * @author Aris
 */
public class controlador {
    private main_gui vista;
    private int [][] aviable;
    private int [] [] mpallocated;
    private int []rsystem;
    private int process;
    private int resources;

    public controlador(main_gui vista,int[][] aviable, int[][] mpallocated, int[] rsystem, int process, int resources) {
        this.vista=vista;
        this.aviable = aviable;
        this.mpallocated = mpallocated;
        this.rsystem = rsystem;
        this.process = process;
        this.resources = resources;
    }
}

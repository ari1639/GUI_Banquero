
package controlador;
import UI.main_gui;
import UI.start_menu;
import Modelo.model;
/**
 *
 * @author Aris
 */
public class controlador {
    private main_gui vista;
    private start_menu vista0;
    private int [][] mrmax;
    private int [] [] mpallocated;
    private int []rsystem;
    private int process;
    private int resources;
    private javax.swing.JTextField[][] matrixAP;
    private javax.swing.JTextField[][] matrixMP;
    private javax.swing.JTextField[] vectorR;
    private model m;
    public controlador(main_gui vista,start_menu vista0) {
        m = new model(this);
        this.vista=vista;
        this.vista0=vista0;
        this.process=vista0.getCP();
        this.resources=vista0.getRP();
        this.matrixAP=vista.getMatrixAP();
        this.matrixMP=vista.getMatrixMP();
        this.vectorR=vista.getVectorR();
    }
    
    public void initMaN(){
        vista.setM(process);
        vista.setN(resources);
    }
    public void initVector(){
        for(int i=0;i<resources;i++){
            rsystem[i]=Integer.parseInt(vectorR[i].getText());
        }
    }
    public void initMatrixAP(){
        for(int i=0;i<process;i++){
            for(int j=0;j<resources;j++){
                mpallocated[i][j]=Integer.parseInt(matrixAP[i][j].getText());
            }
        }
    }
    public void initMatrixMP(){
        for(int i=0;i<process;i++){
            for(int j=0;j<process;j++){
                mrmax[i][j]=Integer.parseInt(matrixMP[i][j].getText());
            }
        }
    }

    public int[][] getMrmax() {
        return mrmax;
    }

    public int[][] getMpallocated() {
        return mpallocated;
    }

    public int[] getRsystem() {
        return rsystem;
    }

    public int getProcess() {
        return process;
    }

    public int getResources() {
        return resources;
    }
    
}

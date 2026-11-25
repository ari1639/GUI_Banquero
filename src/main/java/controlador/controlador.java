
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
    private int []mre;
    private int process;
    private int resources;
    private int pk;
    private String status;
    private javax.swing.JTextField[][] matrixAP;
    private javax.swing.JTextField[][] matrixMP;
    private javax.swing.JTextField[] vSR;
    private javax.swing.JTextField[] vectorR;
    private model modelo;
    public controlador(main_gui vista,start_menu vista0) {
        this.modelo=null;
        this.vista=vista;
        this.vista0=vista0;
        this.process=vista0.getCP();
        this.resources=vista0.getRP();
        this.matrixAP=vista.getMatrixAP();
        this.matrixMP=vista.getMatrixMP();
        this.vectorR=vista.getVectorR();
        this.vSR=vista.getMSR();
        this.pk=vista.getPk();
        rsystem = new int[resources];
        mre = new int[resources];
        mpallocated = new int [process][resources];
        mrmax = new int [process][resources];
    }
    public void setStatus(String status){
        this.status=status;
        vista.setS(status);
    }

    public main_gui getVista() {
        return vista;
    }

    public int getPk() {
        return pk;
    }
    public boolean validar() {
        if (pk < 0 || pk >= process) {
            System.out.println("Fallo en validar linea 55 pk fuera de rango");
            return false;
        }
        for (int i = 0; i < process; i++) {
            for (int j = 0; j < resources; j++) {
                if (mrmax[i][j] < 0 || mpallocated[i][j] < 0) {
                    System.out.println("Fallo en vlaidar linea 62 mrmax[i][j] negativo o mpallocated[i][j] negativo");
                    return false;
                }
            }
        }
        for (int j = 0; j < resources; j++) {
            if (rsystem[j] < 0 || mre[j] < 0) {
                System.out.println("Fallo en validar linea 69 rystem[j]<0 o mre[j] <0");
                return false;
            }
        }
        return true;
    }
   public boolean NulosVector(javax.swing.JTextField[] vector) {
        if (vector == null) {
            System.out.println("vector es null");
            return true;
        }
        for (int i = 0; i < resources; i++) {
            if (parsearEnteroNoNegativo(vector[i]) == null) {
                String txt = (vector[i] == null) ? "campo null" : "'" + vector[i].getText() + "'";
                System.out.println("Fallo en vSR[" + i + "] -> " + txt);
                return true;
            }
        }
        return false;
    }
    private Integer parsearEnteroNoNegativo(javax.swing.JTextField campo) {
        if (campo == null) {
            return null;
        }
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            return null;
        }
        try {
            int valor = Integer.parseInt(texto);
            if (valor < 0) {
                return null;
            }
            return valor;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
    public boolean NulosMatrix(javax.swing.JTextField [][] campos){
        if(campos==null){
            System.out.println("Fallo en NulosMatrix campos=null");
            return true;
        }
        for(int i=0;i<process;i++){
            if(campos[i]==null){
                System.out.println("Fallo NulosMatrix en campos[i]=null");
                return true;
            }
            for(int j=0;j<resources;j++){
                if(parsearEnteroNoNegativo(campos[i][j])==null){
                    System.out.println("Fallo en NulosMatrix en campos[i][j]=null");
                    return true;
                }
            }
        }
        return false;
    }
    public boolean  validateNull(){
        this.vSR = vista.getMSR();
        this.pk = vista.getPk();
        if (NulosMatrix(matrixAP)) {
            System.out.println("Fallo en matrixAP");
            return false;
        }
        if (NulosMatrix(matrixMP)) {
            System.out.println("Fallo en matrixMP");
            return false;
        }
        if (NulosVector(vectorR)) {
            System.out.println("Fallo en vectorR");
            return false;
        }
        if (NulosVector(vSR)) {
            System.out.println("Fallo en vSR (solicitud)");
            return false;
        }
        return true;
    }
    
    public void init() {
        if (modelo == null) {
            if (validateNull()) {
                initMaN();
                initVector();
                initMRE();
                initMatrixAP();
                initMatrixMP();
                if (validar()) {
                    this.modelo = new model(this);
                    modelo.init();
                } else {
                    System.out.println("Fallo en validar() en init linea 147");
                    vista.excep();
                }
            } else {
                System.out.println("Fallo en init linea 147, modelo!=null");
                vista.excep();
            }
        } else {
            actualizarSolicitudActual();
            modelo.init();
        }
    }
    public void actualizarSolicitudActual() {
        this.pk = vista.getPk();
        this.vSR = vista.getMSR();
        if (NulosVector(vSR) || pk < 0 || pk >= process) {
            System.out.println("Fallo en actualizarSolicitydActual linea 158");
            vista.excep();
            return;
        }
        initMRE();
        modelo.prepararSolicitud(pk, mre);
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
    
    public void initMRE(){
            for(int j=0;j<resources;j++){
                mre[j]=Integer.parseInt(vSR[j].getText());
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
            for(int j=0;j<resources;j++){
                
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

    public int[] getMre() {
        return mre;
    }

    public void setMre(int[] mre) {
        this.mre = mre;
    }
    
}

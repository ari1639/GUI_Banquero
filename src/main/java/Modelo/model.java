package Modelo;
import controlador.controlador;
import java.util.Arrays;
public class model {
    private controlador c;
    private int m;
    private int n;
    private int [][]need;
    private int [] request;
    private int [][] max;
    private int [][] allocation;
    private int [] resources;
    private int [] available;
    private boolean [] finish;
    private int [] work;
    private int [] secuencia;
    private int pk;
    private int s;
    public model(controlador c){
        this.c=c;
        this.m=c.getProcess();
        this.n=c.getResources();
        this.finish=new boolean[m];
        this.max=c.getMrmax();
        this.allocation=c.getMpallocated();
        this.resources=c.getRsystem();
        this.need = new int [m][n];
        this.request=c.getMre();
        this.available = new int[n];
        this.pk=c.getPk();
        for(int i=0;i<m;i++){
            for(int j=0;j<n;j++){
                
                this.need[i][j]=max[i][j]-allocation[i][j];
            }
        }
        for(int i=0;i<m;i++){
            
            this.finish[i]=false;
        }
        for(int j=0;j<n;j++){
            int resources_used=0;
            for(int i=0;i<m;i++){
                resources_used+=allocation[i][j];
            }
            
            this.available[j]=resources[j]-resources_used;
        }
        this.work= Arrays.copyOf(available, available.length);
    }
    public void prepararSolicitud(int pk, int[] req) {
        this.pk = pk;
        this.request = req;
    }
    public boolean NeedWork(int i, int []w){
           for(int j=0;j<n;j++){
                if(need[i][j]>w[j]){
                    return false;
                }
        }
        return true;
    }
    
    public boolean esSeguro() {
        Arrays.fill(finish, false);
        work = Arrays.copyOf(available, available.length);

        int k = 0;
        int[] sec = new int[m];

        while (k < m) {
            boolean encontrado = false;

            for (int i = 0; i < m; i++) {
                if (!finish[i] && NeedWork(i, work)) {

                    for (int j = 0; j < n; j++) {
                        work[j] += allocation[i][j];
                    }

                    finish[i] = true;
                    sec[k++] = i;
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                secuencia = new int[0];
                return false;
            }
        }

        secuencia = sec;
        return true;
    }
    
    private boolean procesoCompletado(int i) {
        for (int j = 0; j < n; j++) {
            if (need[i][j] != 0) {
                return false;
            }
        }
        return true;
    }
    
    public int pedir(int i,int [] req){
        for(int j=0;j<n;j++){
            if(req[j]>need[i][j]){
                return -1;
            }
        }
        for(int j=0;j<n;j++){
            if(req[j]>available[j]){
                return 1;
            }
        }
        for(int j=0;j<n;j++){
            available[j] -=req[j];
            allocation[i][j] +=req[j];
            need[i][j] -= req[j];
        }
        boolean completo = procesoCompletado(i);
        if(esSeguro()){
            if (completo) {
                for (int j = 0; j < n; j++) {
                    available[j] += allocation[i][j];
                    allocation[i][j] = 0;
                }
                finish[i] = true;
            }
            return 0;
        }
        
        
        for(int j=0;j<n;j++){
            available[j] +=req[j];
            allocation[i][j] -=req[j];
            need[i][j] += req[j];
        }
        return 2;
    }
    public int solicitarRecursos(int proceso, int[] req) {
        return pedir(proceso, req);
    }
    public int[] getSecuencia() {
        return Arrays.copyOf(secuencia, secuencia.length);
    }
    public void init(){
        s = solicitarRecursos(pk,request);
        switch (s) {
            case -1:
                c.setStatus("Error la solocitud superio la cantidad de recursos necesarios");
                break;
            case 0:
                c.getVista().actualizarMatrizAsignacion(allocation, m, n);
                c.setStatus("Solicitud aceptada para el proceso:"+pk+". Estado seguro");
                break;
            case 1:
                c.setStatus("Recursos insuficientes. El proceso debe esperar");
                break;
            case 2:
                c.setStatus("Solicitud rechazada. Estado inseguro");
                break;
            default:
                break;
        }
    }
}

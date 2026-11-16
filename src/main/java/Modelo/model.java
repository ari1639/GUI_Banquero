package Modelo;
import controlador.controlador;
import java.util.Arrays;
public class model {
    private controlador c;
    private int m;
    private int n;
    private int [][]need;
    private int [][] mre;
    private int [] request;
    private int [][] max;
    private int [][] allocation;
    private int [] resources;
    private int [] available;
    private boolean [] finish;
    private int [] work;
    public model(controlador c){
        this.c=c;
        this.m=c.getProcess();
        this.n=c.getResources();
        this.finish=new boolean[m];
        this.max=c.getMrmax();
        this.allocation=c.getMpallocated();
        this.resources=c.getRsystem();
       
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
    
    public boolean NeedWork(int i, int []w){
           for(int j=0;j<n;j++){
                if(need[i][j]>w[j]){
                    return false;
                }
        }
        return true;
    }
    
    public boolean esSeguro(){
        int k=0;
        int sec[] = new int[m];
        while(k<m){
            boolean encontrado=false;
            for(int i=0;i<m;i++){
                if(!finish[i] && NeedWork(i,work)){
                    for(int j=0;j<n;j++){
                        work[j]+=allocation[i][j];
                    }
                    finish[i]=true;
                    sec[k++]=i;
                    encontrado=true;
                    break;
                }
            }
            if(!encontrado){
                return false;
            }
        }
        return true;
    }
    public boolean pedir(int i,int [] req){
        for(int j=0;j<n;j++){
            if(req[j]>need[i][j]){
                return false;
            }
        }
        for(int j=0;j<n;j++){
            if(req[j]>available[j]){
                return false;
            }
        }
        for(int j=0;j<n;j++){
            available[j] -=req[j];
            allocation[i][j] +=req[j];
            need[i][j] -= req[j];
        }
        if(esSeguro()){
            return true;
        }
        
        for(int j=0;j<n;j++){
            available[j] +=req[j];
            allocation[i][j] -=req[j];
            need[i][j] += req[j];
        }
        return false;
    }
    public void Banquero(){
        for(int i=0;i<m;i++){
            for(int j=0;j<n;j++){
                mre[i][j]=request[j];
            }
            pedir(i,request);
        }
    }
}

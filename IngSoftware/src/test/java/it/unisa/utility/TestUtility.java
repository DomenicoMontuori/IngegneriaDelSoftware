package it.unisa.utility;

public class TestUtility {
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String WHITE  = "\u001B[0m";

    public static void printWarning(String message) {
        System.out.println(YELLOW+message+WHITE);
    }
    public static void printInfo(String message) {
        System.out.println(BLUE+message+WHITE);
    }
    public static void printSection(String name) {
        System.out.println("**************************************************************************");
        System.out.println(name);
        System.out.println("**************************************************************************");
    }

    public static class Formatter {
        Integer len;
        private Integer i;
        public Formatter(Integer a) {this.len = a;this.i = Integer.valueOf(0);printInfo("Iniziando l'inserimento di "+len.toString()+" elementi");}
        public void add(String id) {
            this.i+=1;
            printInfo("\t["+i+"/"+len+"] {"+id+"} Aggiunto correttamente");
        }
        public void notAdd(String id,String err) {
            this.i+=1;
            printWarning("\t["+i+"/"+len+"] {"+id+"} Non aggiunto correttamente. Errore: "+err);
        }
        public void list(String id, String msg) {
            this.i+=1;
            printInfo("\t["+i+"/"+len+"] {"+id+"} "+msg);
        }
        public void reset(int len) {
            this.i=0;
            this.len = len;
        }
        public int getI() {return this.i;}
    }
}

import java.io.Serializable;

public class FasilitasParkir implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaArea;
    private int kapasitas;

    public FasilitasParkir(String namaArea, int kapasitas) {
        this.namaArea = namaArea;
        this.kapasitas = kapasitas;
    }

    public void tampilkanInfo() {
        System.out.println("Area parkir: " + namaArea);
        System.out.println("Kapasitas area: " + kapasitas + " kendaraan");
    }
}
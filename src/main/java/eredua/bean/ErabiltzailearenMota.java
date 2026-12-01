package eredua.bean;

public class ErabiltzailearenMota {

    private String erabMota;
    private int kodea;

    public ErabiltzailearenMota() {
    }

    public ErabiltzailearenMota(int kodea, String erabMota) {
        this.kodea = kodea;
        this.erabMota = erabMota;
    }

    public String getErabMota() {
        return erabMota;
    }

    public void setErabMota(String erabMota) {
        this.erabMota = erabMota;
    }

    public int getKodea() {
        return kodea;
    }

    public void setKodea(int kodea) {
        this.kodea = kodea;
    }

    @Override
    public String toString() {
        return erabMota;
    }

    @Override
    public int hashCode() {
        return 31 + kodea;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        ErabiltzailearenMota other = (ErabiltzailearenMota) obj;
        return kodea == other.kodea;
    }
}
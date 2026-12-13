
public class DoubleDegree {
    int id;
    String university;
    String country;
    String scheme;
    double minGpa;
    double minEnglish;
    long cost;
    int itsYears;
    int abroadYears;
    int departSem;
    double score;
    int curr;
    double[] parts = new double[5];

    public DoubleDegree(int id, String university, String country, String scheme, double minGpa, double minEnglish, long cost, int curr) {
        this.id = id;
        this.university = university;
        this.country = country;
        this.scheme = scheme;
        this.minGpa = minGpa;
        this.minEnglish = minEnglish;
        this.cost = cost;
        this.itsYears = Integer.parseInt(scheme.substring(0, 1));
        this.abroadYears = Integer.parseInt(scheme.substring(2, 3));
        this.departSem = itsYears * 2 + 1;
        this.curr = curr;
    
    }
}
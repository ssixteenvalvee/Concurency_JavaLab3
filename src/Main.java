import domain.*;
import management.*;
import workers.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Simulation sim = new Simulation();
        sim.run();
    }
}

public class SmartCampusSystem {

    // Capability: report the resource's energy use or generation
    interface EnergyMonitor {
        String getName();
        double getEnergy();

        default String getStatus() {
            return "Energy information available";
        }
    }

    // Capability: turn a resource on or off
    // This interface also defines getStatus(), creating the conflict.
    interface Controllable {
        void switchOn();
        void switchOff();

        default String getStatus() {
            return "Control information available";
        }
    }

    // Capability: calculate energy cost
    interface CostCalculable {
        double getCost();
    }

    // Capability: report renewable energy and savings
    interface RenewableEnergy extends EnergyMonitor {
        double getSavings();
    }

    // A classroom can monitor energy, be controlled, and have a cost
    static class Classroom implements EnergyMonitor, Controllable, CostCalculable {
        boolean on = false;

        public String getName() { return "Smart Classroom"; }
        public double getEnergy() { return 12.5; }
        public double getCost() { return getEnergy() * 8; }

        public void switchOn() { on = true; }
        public void switchOff() { on = false; }

        // Resolves the conflict: this class supplies its own getStatus()
        public String getStatus() {
            return on ? "ON" : "OFF";
        }
    }

    // A computer lab has the same capabilities as a classroom
    static class ComputerLab implements EnergyMonitor, Controllable, CostCalculable {
        boolean on = false;

        public String getName() { return "Computer Laboratory"; }
        public double getEnergy() { return 35; }
        public double getCost() { return getEnergy() * 8; }

        public void switchOn() { on = true; }
        public void switchOff() { on = false; }

        // Resolves the same default-method conflict
        public String getStatus() {
            return on ? "ON" : "OFF";
        }
    }

    // An EV charging station also has a cost and can be controlled
    static class EVStation implements EnergyMonitor, Controllable, CostCalculable {
        boolean on = false;

        public String getName() { return "EV Charging Station"; }
        public double getEnergy() { return 20; }
        public double getCost() { return getEnergy() * 10; }

        public void switchOn() { on = true; }
        public void switchOff() { on = false; }

        // Resolves the same default-method conflict
        public String getStatus() {
            return on ? "ON" : "OFF";
        }
    }

    // A solar unit generates energy and saves money
    static class SolarUnit implements RenewableEnergy {
        public String getName() { return "Solar Power Unit"; }
        public double getEnergy() { return 50; }
        public double getSavings() { return getEnergy() * 8; }
    }

    // This method works with any resource that implements EnergyMonitor
    static void showResource(EnergyMonitor resource) {
        System.out.println("\nResource: " + resource.getName());
        System.out.println("Energy: " + resource.getEnergy() + " kWh");
        System.out.println("Status: " + resource.getStatus());

        if (resource instanceof RenewableEnergy) {
            RenewableEnergy solar = (RenewableEnergy) resource;
            System.out.println("Estimated savings: ₹" + solar.getSavings());
        } else if (resource instanceof CostCalculable) {
            CostCalculable costResource = (CostCalculable) resource;
            System.out.println("Operating cost: ₹" + costResource.getCost());
        }
    }

    public static void main(String[] args) {
        Classroom classroom = new Classroom();
        ComputerLab lab = new ComputerLab();
        EVStation ev = new EVStation();
        SolarUnit solar = new SolarUnit();

        // Turn on the controllable resources
        classroom.switchOn();
        lab.switchOn();
        ev.switchOn();

        // Store different resource types using one interface type
        EnergyMonitor[] resources = {classroom, lab, ev, solar};

        // Process each resource through the EnergyMonitor interface
        for (EnergyMonitor resource : resources) {
            showResource(resource);
        }
    }
}
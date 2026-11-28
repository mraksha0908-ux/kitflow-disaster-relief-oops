package com.kitflow.util;

import com.kitflow.exception.KitFlowException;
import com.kitflow.model.DisasterZone;
import com.kitflow.model.FoodKit;
import com.kitflow.model.MedicalKit;
import com.kitflow.model.ReliefRequest;
import com.kitflow.model.ShelterKit;
import com.kitflow.model.WaterKit;
import com.kitflow.service.AllocationEngine;
import com.kitflow.service.InventoryService;
import com.kitflow.service.ZoneRegistry;

/**
 * SAMPLE DATA SEEDER: Loads illustrative Tamil Nadu disaster relief zones,
 * initial kit inventory, and the 7 acceptance-test requests.
 */
public class DataSeeder {
    public static void seedSampleData(ZoneRegistry zones, InventoryService inventory)
            throws KitFlowException {
        zones.addZone(new DisasterZone("Z01", "Chennai Coastal Belt", 9, 45000, 3, 35));
        zones.addZone(new DisasterZone("Z02", "Cuddalore Delta", 8, 30000, 2, 30));
        zones.addZone(new DisasterZone("Z03", "Madurai Riverside", 6, 12000, 1, 25));
        zones.addZone(new DisasterZone("Z04", "Nagapattinam Coast", 9, 38000, 4, 40));
        zones.addZone(new DisasterZone("Z05", "Theni Hill Villages", 5, 8000, 5, 20));

        inventory.addKit(new FoodKit("F01", "Dry Ration Food Kit", 400, 180));
        inventory.addKit(new WaterKit("W01", "Drinking Water Pack", 600, 20));
        inventory.addKit(new MedicalKit("M01", "First-Aid Medical Kit", 150, false));
        inventory.addKit(new MedicalKit("M02", "Insulin Cold-Chain Kit", 60, true));
        inventory.addKit(new ShelterKit("S01", "Tarpaulin Shelter Kit", 200, 5));
    }

    /** Submits the 7 fixed acceptance-test requests in exact order (#1001..#1007). */
    public static void seedDemoRequests(ZoneRegistry zones, AllocationEngine engine)
            throws KitFlowException {
        ReliefRequest.resetSequence();
        engine.submit(zones, "Z01", "W01", 300); // #1001 -> 86.88
        engine.submit(zones, "Z02", "M02", 40);  // #1002 -> 82.50
        engine.submit(zones, "Z03", "F01", 150); // #1003 -> 34.70
        engine.submit(zones, "Z04", "M02", 40);  // #1004 -> 100.20
        engine.submit(zones, "Z05", "S01", 60);  // #1005 -> 28.62
        engine.submit(zones, "Z04", "F01", 300); // #1006 -> 66.80
        engine.submit(zones, "Z01", "F01", 200); // #1007 -> 69.50
    }
}

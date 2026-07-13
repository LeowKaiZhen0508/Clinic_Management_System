// filepath: c:\Users\Wai Kit Liew\Desktop\assignments\Y2S1\DSA_ASG_NEW (3)\DSA_ASG_NEW\src\DAO\PaymentDAO.java
package dao;

import customizeADT.CustomizeADT;
import entity_implementation.Payment;
import entity_interface.PaymentInterface;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;

public class PaymentDAO {
    private static final String FILE_PATH = "src/data/payments.txt";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

    public CustomizeADT<String, PaymentInterface, PaymentInterface> loadFromFile() {
        CustomizeADT<String, PaymentInterface, PaymentInterface> map = new CustomizeADT<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                // paymentId;patientId;amount;dateISO;status;details
                String[] parts = line.split(";", 6);
                if (parts.length >= 6) {
                    Payment p = new Payment();
                    p.setPaymentId(parts[0]);
                    p.setPatientId(parts[1]);
                    p.setAmount(Double.parseDouble(parts[2]));
                    p.setDate(DATE_FORMAT.parse(parts[3]));
                    p.setStatus(parts[4]);
                    p.setDetails(parts[5]);
                    map.put(p.getPaymentId(), p);
                }
            }
        } catch (IOException | java.text.ParseException e) {
            // file may not exist yet; ignore
        }
        return map;
    }

    public void saveToFile(CustomizeADT<String, PaymentInterface, PaymentInterface> map) {
        try (FileWriter fw = new FileWriter(FILE_PATH)) {
            Object[] keys = map.keys();
            for (Object k : keys) {
                PaymentInterface p = map.get((String) k);
                if (p != null) {
                    String line = String.join(";", 
                        p.getPaymentId(),
                        p.getPatientId(),
                        String.valueOf(p.getAmount()),
                        DATE_FORMAT.format(p.getDate()),
                        p.getStatus(),
                        (p.getDetails() == null ? "" : p.getDetails().replace("\n", " ")));
                    fw.write(line + "\n");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
package com.example.server;

import com.example.db.DBService;
import com.example.db.DBServiceImpl;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMI Server application.
 * This class creates the RMI Registry and binds the DBService implementation
 * so clients can look it up.
 */
public class RMIServer {

    public static void main(String[] args) {
        try {
            // Create an instance of the remote object implementation
            DBService service = new DBServiceImpl();

            // Create an RMI registry on port 1099 (default RMI port)
            // If a registry is already running, this will return a reference to it.
            // If not, it will create one.
            Registry registry = LocateRegistry.createRegistry(1099);
            System.out.println("RMI Registry created on port 1099.");

            // Bind the remote object to a name in the registry
            // Clients will use this name to look up the object
            registry.rebind("DBService", service);
            System.out.println("DBService bound in registry. Server ready.");

        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}
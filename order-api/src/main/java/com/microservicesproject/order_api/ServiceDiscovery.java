package com.microservicesproject.order_api;

import org.xbill.DNS.Lookup;
import org.xbill.DNS.Record;
import org.xbill.DNS.SRVRecord;
import org.xbill.DNS.Type;

public class ServiceDiscovery {

    public static String resolve(String serviceName) throws Exception {

        // Look up the SRV record registered by AWS Cloud Map
        Lookup lookup = new Lookup(serviceName, Type.SRV);
        Record[] records = lookup.run();

        if (records == null || records.length == 0) {
            throw new RuntimeException(
                    "Service not found: " + serviceName
            );
        }

        // Get the first SRV record
        SRVRecord srv = (SRVRecord) records[0];

        String host = srv.getTarget().toString(true);
        int port = srv.getPort();

        // Resolve the service hostname to an IP address
        Lookup hostLookup = new Lookup(host, Type.A);

        Record[] hostRecords = hostLookup.run();

        if (hostRecords == null || hostRecords.length == 0) {
            throw new RuntimeException(
                    "Host not found: " + host
            );
        }

        String ip = hostRecords[0].rdataToString();

        return "http://" + ip + ":" + port;
    }
}
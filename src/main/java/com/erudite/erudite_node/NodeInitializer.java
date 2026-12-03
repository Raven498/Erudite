package com.erudite.erudite_node;
public class NodeInitializer {

}
/*
@Component
public class NodeInitializer {
    @Autowired
    DevInterface devInterface;
    String ip;

    public NodeInitializer() throws UnknownHostException {
        ip = InetAddress.getLocalHost().getHostAddress();
    }

    @EventListener
    public void registerNode(ApplicationReadyEvent event){
        // USE ONLY WITH K8S DEPLOYMENT
        //ip = System.getenv("POD_IP");
        try{
            if(devInterface.getPodsByIp(ip).isEmpty()){
                // Write to db
                devInterface.addPod(ip);
            }
        } catch(Exception e){
            System.out.println("Postgres DB connection error - moving on");
        }

    }
}

 */

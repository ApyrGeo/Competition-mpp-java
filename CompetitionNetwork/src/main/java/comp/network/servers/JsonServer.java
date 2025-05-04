package comp.network.servers;

import comp.network.jsonprotocol.CompetitionClientJsonWorker;
import comp.network.protobuff.ProtoCompetitionWorker;
import comp.services.ICompetitionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.Socket;

public class JsonServer extends AbstractConcurrentServer{
    private ICompetitionService server;
    private static Logger logger = LogManager.getLogger(JsonServer.class);
    public JsonServer(int port, ICompetitionService server) {
        super(port);
        this.server = server;
        logger.info("JsonServer started");
    }


    @Override
    protected Thread createWorker(Socket client) {
        ProtoCompetitionWorker worker = new ProtoCompetitionWorker(server, client);
        return new Thread(worker);
    }
}

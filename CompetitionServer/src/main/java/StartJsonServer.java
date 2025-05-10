import comp.network.protobuff.GRPCService;
import comp.network.servers.AbstractServer;
import comp.network.servers.JsonServer;
import comp.network.servers.ProtoServer;
import comp.network.servers.ServerException;
import comp.persistance.ChallengeRepository;
import comp.persistance.DB.ChallengeDBRepository;
import comp.persistance.DB.KidDBRepository;
import comp.persistance.DB.RegistrationDBRepository;
import comp.persistance.DB.UserDBRepository;
import comp.persistance.KidRepository;
import comp.persistance.RegistrationRepository;
import comp.persistance.UserRepository;
import comp.persistance.hibernate.KidHRepository;
import comp.persistance.hibernate.UserHRepository;
import comp.services.ICompetitionService;
import competition.server.CompetitionServiceImplementation;
import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartJsonServer {
    public static int defaultPort = 55555;
    private static Logger logger = LogManager.getLogger(StartJsonServer.class);

    public static void main(String[] args) throws IOException, InterruptedException {
        Properties serverProps = new Properties();
        try{
            serverProps.load(StartJsonServer.class.getResourceAsStream("/competitionserver.properties"));
            logger.info("Server properties set: {}", serverProps);
        } catch (IOException e) {
            logger.error("Cannot find competitionserver.properties");
            logger.debug("Looking for file in "+(new File(".")).getAbsolutePath());
            return;
        }

        //UserRepository userRepository = new UserDBRepository(serverProps);
        //KidRepository kidRepository = new KidDBRepository(serverProps);
        UserRepository userRepository = new UserHRepository();
        KidRepository kidRepository = new KidHRepository();

        RegistrationRepository registrationRepository = new RegistrationDBRepository(serverProps);
        ChallengeRepository challengeRepository = new ChallengeDBRepository(serverProps);

        ICompetitionService service = new CompetitionServiceImplementation(userRepository,kidRepository,registrationRepository, challengeRepository);

        int competitionServerPort = defaultPort;
        try{
            competitionServerPort = Integer.parseInt(serverProps.getProperty("competition.server.port"));
        }catch (NumberFormatException e){
            logger.error("Wrong port number {}", competitionServerPort);
            logger.debug("Using default port {}", defaultPort);
        }
        logger.debug("Competition server port: {}", competitionServerPort);
        //AbstractServer server = new JsonServer(competitionServerPort, service);
//        AbstractServer server = new ProtoServer(competitionServerPort, service);
//        try{
//            server.start();
//        }
//        catch (ServerException e) {
//            logger.error("Cannot start competition server: {}", e.getMessage());
//        }

        //var server = new GRPCService(service);
        var server = Grpc.newServerBuilderForPort(competitionServerPort, InsecureServerCredentials.create())
                .addService(new GRPCService(service))
                .build();

        server.start();
        server.awaitTermination();
    }
}

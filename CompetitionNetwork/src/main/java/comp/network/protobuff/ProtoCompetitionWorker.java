package comp.network.protobuff;

import com.google.gson.Gson;
import comp.model.*;

import comp.network.exceptions.NetworkServerException;
import comp.network.protobuff.protocol.*;

import comp.network.protobuff.protocol.Kid;
import comp.network.protobuff.protocol.User;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;

import java.io.*;
import java.net.Socket;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProtoCompetitionWorker implements Runnable, ICompetitionObserver {
    private ICompetitionService server;
    private Socket connection;
    private InputStream input;
    private OutputStream output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(comp.network.jsonprotocol.CompetitionClientJsonWorker.class);

    public ProtoCompetitionWorker(ICompetitionService server, Socket connection){
        this.server = server;
        this.connection = connection;
        gsonFormatter = new Gson();
        try{
            output = connection.getOutputStream();
            input = connection.getInputStream();
            connected = true;
        }catch(IOException e){
            logger.error(e);
            logger.error(e.getStackTrace());
        }

    }



    @Override
    public void run() {
        while(connected){
            try{
                System.out.println("Waiting requests ...");
                Request request= Request.parseDelimitedFrom(input);
                System.out.println("Request received: "+request);
                Response response=handleRequest(request);
                if (response!=null){
                    sendResponse(response);
                }
            }catch(IOException e){
                logger.error(e);
                logger.error(e.getStackTrace());
            }

            try{
                Thread.sleep(1000);
            }catch(InterruptedException e){
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        }catch(IOException e){
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }

    @Override
    public void addedRegistration(comp.model.Registration[] registrations, Map<String, Long> counts) throws CompetitionException {
        Response resp = ProtocolUtils.createAddedRegistrationResponse(registrations, counts);
        logger.debug("New registration received:{}");
        try {
            sendResponse(resp);
        }catch(IOException e){
            throw new NetworkServerException("Sending error: " + e.getMessage());
        }
    }

    private void sendResponse(Response response) throws IOException {
        System.out.println("sending response "+response);
        synchronized (output) {
            response.writeDelimitedTo(output);
            //output.writeObject(response);
            output.flush();
        }
    }

    private static Response okResponse = ProtocolUtils.createOkResponse();

    private Response handleRequest(Request request) {
        switch(request.getType()){
            case LOG_IN:{
                logger.debug("Received login request: {}", request.getUser());
                User udto = request.getUser();
                //udto.setPassword(TextUtils.hashPassword(udto.getPassword()));
                try{
                    comp.model.hibernate.User user = server.login(ProtoUtils.getFromProto(udto), this);
                    return ProtocolUtils.createLoginResponse(user);
                }catch (NetworkServerException ex){
                    connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case ADD_REGISTRATION:{

                comp.model.Registration registration = ProtoUtils.getFromProto(request.getRegistration());
                logger.debug("Received registration add request: {}", registration);
                try{
                    server.addRegistration(registration);
                    return okResponse;
                } catch (NetworkServerException ex){
                    //connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case ADD_KID: {
                Kid kdto = request.getKid();
                comp.model.hibernate.Kid k = ProtoUtils.getFromProto(kdto);
                logger.debug("Received kid add request: {}", k);
                try{
                    server.addKid(k);
                    return okResponse;
                }catch (NetworkServerException ex){
                    connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_REGISTRATIONS:{
                logger.debug("Received get registrations request");
                String name = request.getName();
                String ageGroup = request.getAgeGroup();
                try{
                    comp.model.Registration[] registrations = server.getRegistrations(name, ageGroup).toArray(new comp.model.Registration[0]);
                    return ProtocolUtils.createGetRegistrationsResponse(registrations);
                }catch (NetworkServerException ex){
                    //connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_CHALLENGES:{
                logger.debug("Received get challenges request");
                try{
                    comp.model.Challenge[] challenges = server.getChallenges().toArray(new comp.model.Challenge[0]);
                    return ProtocolUtils.createGetChallengesResponse(challenges);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_KID: {
                logger.debug("Received get kid request");
                try{
                    String name = request.getKid().getName();
                    String CNP = request.getKid().getCNP();
                    comp.model.hibernate.Kid kid = server.getKid(name, CNP);

                    return ProtocolUtils.createGetKidResponse(kid);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case LOG_OUT:{
                logger.debug("Logout request {}", request.getUser());
                User udto = request.getUser();
                comp.model.hibernate.User user=ProtoUtils.getFromProto(udto);
                try {
                    server.logout(user, this);
                    connected=false;
                    return okResponse;
                } catch (NetworkServerException e) {
                    return ProtocolUtils.createErrorResponse(e.getMessage());
                }
            }
            case GET_NR_REG_KID:{
                logger.debug("Received get nr registration request");
                comp.model.hibernate.Kid kid = ProtoUtils.getFromProto(request.getKid());
                try{
                    Integer count =  server.getNrRegistrations(kid);
                    return ProtocolUtils.createGetNrRegsResponse(count);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_REG_COUNTS:{
                logger.debug("Received get nr registrations request");
                try{
                    Map<String, Long> counts = server.getRegistrationCounts();
                    return ProtocolUtils.createGetRegistrationCountsResponse(counts);
                }catch (NetworkServerException ex){
                    return ProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
        }
        return ProtocolUtils.createErrorResponse("Invalid");
    }
}


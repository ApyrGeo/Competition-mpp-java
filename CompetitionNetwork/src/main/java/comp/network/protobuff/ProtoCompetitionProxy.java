package comp.network.protobuff;

import com.google.gson.Gson;
import comp.model.hibernate.*;
import comp.model.Registration;
import comp.model.Challenge;


import comp.network.exceptions.NetworkClientException;
import comp.network.exceptions.ErrorResponseException;
import comp.network.protobuff.protocol.Request;
import comp.network.protobuff.protocol.Response;
import comp.network.utils.TextUtils;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ProtoCompetitionProxy implements ICompetitionService {
    private String host;
    private int port;

    private ICompetitionObserver client;

    private InputStream input;
    private OutputStream output;
    private Gson gsonFormatter;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(comp.network.jsonprotocol.CompetitionServicesJsonProxy.class);

    public ProtoCompetitionProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses = new LinkedBlockingQueue<Response>();
    }

    @Override
    public void addKid(Kid kid) {
        logger.debug("Trying to add kid {}", kid);
        Request req = ProtocolUtils.createAddKidRequest(kid);
        sendRequest(req);
        logger.debug("Sent request to server: {}", req.toString());
        Response response = readResponse();
        logger.debug("Received response from server: {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR) {
            String err = response.getErrorMessage();
            throw new NetworkClientException(err);
        }
    }

    @Override
    public void addRegistration(Registration registration) {
        logger.debug("Trying to add registration");
        Request req = ProtocolUtils.createAddRegistrationRequest(registration);

        sendRequest(req);
        logger.debug("Request sent {}", req.toString());
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }

    }

    @Override
    public List<Registration> getRegistrations(String name, String ageGroup) {
        logger.debug("Trying to get registrations");
        Request req = ProtocolUtils.createGetRegistrationsRequest(name, ageGroup);
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }

        return ProtoUtils.getRegistrationsFromProto(response.getRegistrationsList());
    }

    @Override
    public Kid getKid(String name, String CNP){
        logger.debug("Trying to get kid: {}, {}", name, CNP);
        Kid k = new Kid(CNP, name);
        k.setId(-1);
        Request req = ProtocolUtils.createGetKidRequest(k);
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        logger.debug("Tentativa luare copil cu response {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }

        return ProtoUtils.getFromProto(response.getKid());
    }

    @Override
    public User login(User user, ICompetitionObserver client) {
        initiateConnection();
        logger.debug("Trying to login user: {}", user.toString());
        String hashPass = TextUtils.hashPassword(user.getPassword());
        user.setPassword(hashPass);
        user.setId(-1);
        Request req = ProtocolUtils.createLoginReguest(user);
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.LOG_IN){
            this.client = client;
            return ProtoUtils.getFromProto(response.getUser());
        }
        else if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new ErrorResponseException(err);
        }
        else
            return null;
    }

    @Override
    public void logout(User user, ICompetitionObserver client) {
        logger.debug("Trying to logout user: {}", user.toString());
        Request req = ProtocolUtils.createLogoutRequest(user);
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        closeConnection();
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }
    }

    @Override
    public List<Challenge> getChallenges() {
        logger.debug("Trying to get challenges");
        Request req = ProtocolUtils.createGetChallengesRequest();
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }
        return ProtoUtils.getChallengesFromProto(response.getChallengesList());
    }

    @Override
    public Integer getNrRegistrations(Kid k){
        logger.debug("Trying to get nr registrations");
        Request req = ProtocolUtils.createGetNrRegsRequest(k);
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }
        else if (response.getType() == Response.ResponseType.GET_NR_REGS)
            return response.getCount();
        return null;
    }

    @Override
    public Map<String, Long> getRegistrationCounts() {
        logger.debug("Trying to get registration counts");
        Request req = ProtocolUtils.createGetRegistrationCountsRequest();
        logger.debug("Request sent {}", req.toString());
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == Response.ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new ErrorResponseException(err);
        }

        return ProtoUtils.getCountsFromProto(response.getCountsList());
    }

    private void closeConnection() {
        logger.debug("Trying to close connection");
        finished = true;
        try{
            input.close();
            output.close();
            connection.close();
            client=null;
            logger.info("Connection closed");
        }catch(IOException e){
            logger.error(e);
            logger.error(e.getMessage());
        }
    }

    private void sendRequest(Request request) throws CompetitionException {
        try {
            System.out.println("Sending request ..."+request);
            //request.writeTo(output);
            request.writeDelimitedTo(output);
            output.flush();
            System.out.println("Request sent.");
        } catch (IOException e) {
            throw new CompetitionException("Error sending object "+e);
        }
    }

    private Response readResponse() throws CompetitionException {
        Response response = null;
        try{
            response = qresponses.take();
        } catch (InterruptedException e) {
            logger.error(e);
            logger.error(e.getStackTrace());
        }
        return response;
    }

    private void initiateConnection() throws CompetitionException {
        try {
            connection=new Socket(host,port);
            output=connection.getOutputStream();
            input=connection.getInputStream();     //new ObjectInputStream(connection.getInputStream());
            finished=false;
            startReader();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void startReader() {
        logger.debug("Trying to start reader");
        Thread tw = new Thread(new ProtoCompetitionProxy.ReaderThread());
        tw.start();
        logger.info("Reader thread started");
    }

    private void handleUpdate(Response response) {
        if(response.getType() == Response.ResponseType.ADDED_REGISTRATION){
            Registration r= ProtoUtils.getFromProto(response.getRegistration());
            logger.debug("New registration received: {}", r.toString());
            try{
                client.addedRegistration(
                        ProtoUtils.getRegistrationsFromProto(response.getRegistrationsList()).toArray(new Registration[0]),
                        ProtoUtils.getCountsFromProto(response.getCountsList())
                );
            }catch(NetworkClientException e){
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
    }

    private boolean isUpdate(Response response) {
        return response.getType() == Response.ResponseType.ADDED_REGISTRATION;
    }

    private class ReaderThread implements Runnable {
        public void run() {
            while(!finished){
                try{
                    Response response= Response.parseDelimitedFrom(input);

                    System.out.println("response received "+response);

                    if (isUpdate(response))
                        handleUpdate(response);
                    else{
                        try {
                                qresponses.put(response);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                }catch(IOException e){
                        System.out.println("Reading error " + e);
                    }
            }
        }
    }
}


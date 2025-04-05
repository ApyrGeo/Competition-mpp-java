package comp.network.jsonprotocol;

import com.google.gson.Gson;
import comp.model.*;
import comp.network.dtos.CountDTO;
import comp.network.dtos.DTOUtils;
import comp.network.dtos.RegistrationDTO;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class CompetitionServicesJsonProxy implements ICompetitionService {
    private String host;
    private int port;

    private ICompetitionObserver client;

    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private Socket connection;

    private BlockingQueue<Response> qresponses;
    private volatile boolean finished;

    private static Logger logger = LogManager.getLogger(CompetitionServicesJsonProxy.class);

    public CompetitionServicesJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        qresponses = new LinkedBlockingQueue<Response>();
    }

    @Override
    public void addKid(Kid kid) {
        logger.debug("Trying to add kid {}", kid);
        Request req = JsonProtocolUtils.createAddKidRequest(kid);
        sendRequest(req);
        logger.debug("Sent request to server: {}", req.toString());
        Response response = readResponse();
        logger.debug("Received response from server: {}", response.toString());
        if (response.getType() == ResponseType.ERROR) {
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }
    }

    @Override
    public void addRegistration(Registration registration) {
        logger.debug("Trying to add registration");
        Request req = JsonProtocolUtils.createAddRegistrationRequest(registration);

        sendRequest(req);
        logger.debug("Request sent {}", req.toString());
        Response response = readResponse();
        logger.debug("Response received {}", response.toString());
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }

    }

    @Override
    public List<Registration> getRegistrations(String name, String ageGroup) {
        Request req = JsonProtocolUtils.createGetRegistrationsRequest(name, ageGroup);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }

        RegistrationDTO[] regs = response.getRegistrations();
        return List.of(DTOUtils.getFromDTO(regs));
    }

    @Override
    public Kid getKid(String name, String CNP){
        logger.debug("Tentativa luare copil");
        Request req = JsonProtocolUtils.createGetKidRequest(new Kid(CNP, name));
        sendRequest(req);
        Response response = readResponse();
        logger.debug("Tentativa luare copil cu response {}", response.toString());
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }
        return response.getKid();
    }

    @Override
    public User login(User user, ICompetitionObserver client) {
        initiateConnection();
        Request req = JsonProtocolUtils.createLoginReguest(user);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.LOG_IN){
            this.client = client;
            return DTOUtils.getFromDTO(response.getUser());
        }
        else if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            closeConnection();
            throw new CompetitionException(err);
        }
        else
            return null;
    }

    @Override
    public void logout(User user, ICompetitionObserver client) {
        logger.debug("Logging out");
        Request req = JsonProtocolUtils.createLogoutRequest(user);

        sendRequest(req);
        logger.debug("Request sent");
        Response response = readResponse();
        logger.debug("Response gathered");
        closeConnection();
        logger.debug("Connection closed");
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }
    }

    @Override
    public List<Challenge> getChallenges() {
        Request req = JsonProtocolUtils.createGetChallengesRequest();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }
        return List.of(DTOUtils.getFromDTO(response.getChallenges()));
    }

    @Override
    public Integer getNrRegistrations(Kid k){
        Request req = JsonProtocolUtils.createGetNrRegsRequest(k);
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
            throw new CompetitionException(err);
        }
        else if (response.getType() == ResponseType.GET_NR_REGS)
            return response.getCount();
        return null;
    }

    @Override
    public Map<String, Long> getRegistrationCounts() {
        Request req = JsonProtocolUtils.createGetRegistrationCountsRequest();
        sendRequest(req);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR){
            String err = response.getErrorMessage();
        }

        CountDTO[] res = response.getCounts();
        return DTOUtils.getDTO(res);
    }

    private void closeConnection() {
        finished = true;
        try{
            input.close();
            output.close();
            connection.close();
            client=null;
        }catch(IOException e){
            logger.error(e);
            logger.error(e.getMessage());
        }
    }

    private void sendRequest(Request request) throws CompetitionException {
        String reqLine = gsonFormatter.toJson(request);
        try{
            output.println(reqLine);
            output.flush();
        } catch (Exception e) {
            throw new CompetitionException("Sending error: " + e.getMessage());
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
        try{
            gsonFormatter = new Gson();
            connection=new Socket(host,port);
            output = new PrintWriter(connection.getOutputStream());
            output.flush();
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
        }catch (IOException e){
            logger.error(e);
            logger.error(e.getStackTrace());
        }
    }
    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.start();
    }

    private void handleUpdate(Response response) {
        if(response.getType() == ResponseType.ADD_REGISTRATION){
            Registration r= DTOUtils.getFromDTO(response.getRegistration());
            logger.debug("New registration received:{}", r.toString());
            try{
                client.addedRegistration(r);
            }catch(CompetitionException e){
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
    }

    private boolean isUpdate(Response response) {
        return response.getType() == ResponseType.ADD_REGISTRATION;
    }

    private class ReaderThread implements Runnable {
        public void run() {
            while(!finished){
                try{
                    String responseLine = input.readLine();

                    logger.debug("response received: {}", responseLine);
                    Response response = gsonFormatter.fromJson(responseLine, Response.class);
                    if (isUpdate(response)){
                        handleUpdate(response);
                    }
                    else{
                        //try{
                        qresponses.add(response);
                        //}catch(InterruptedException e){
                         //   logger.error(e);
                         //   logger.error(e.getStackTrace());
                        //}
                    }
                }catch(IOException e){
                    logger.error(e);
                    logger.error(e.getStackTrace());
                }
            }
        }
    }
}

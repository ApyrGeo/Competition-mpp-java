package comp.network.jsonprotocol;

import com.google.gson.Gson;
import comp.model.hibernate.Kid;
import comp.model.hibernate.User;
import comp.model.*;
import comp.network.dtos.DTOUtils;
import comp.network.dtos.KidDTO;
import comp.network.dtos.RegistrationDTO;
import comp.network.dtos.UserDTO;
import comp.network.exceptions.NetworkServerException;
import comp.network.utils.TextUtils;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CompetitionClientJsonWorker implements Runnable, ICompetitionObserver {
    private ICompetitionService server;
    private Socket connection;
    private BufferedReader input;
    private PrintWriter output;
    private Gson gsonFormatter;
    private volatile boolean connected;

    private static Logger logger = LogManager.getLogger(CompetitionClientJsonWorker.class);

    public CompetitionClientJsonWorker(ICompetitionService server, Socket connection){
        this.server = server;
        this.connection = connection;
        gsonFormatter = new Gson();
        try{
            output = new PrintWriter(connection.getOutputStream());
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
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
                String requestLine = input.readLine();
                logger.debug("Received request {}", requestLine);
                Request request = gsonFormatter.fromJson(requestLine, Request.class);
                Response response = handleRequest(request);
                if(response != null){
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
    public void addedRegistration(Registration[] registrations, Map<String, Long> counts) throws CompetitionException {
        Response resp = JsonProtocolUtils.createAddedRegistrationResponse(registrations, counts);
        logger.debug("New registration received:{}");
        try {
            sendResponse(resp);
        }catch(IOException e){
            throw new NetworkServerException("Sending error: " + e.getMessage());
        }
    }

    private void sendResponse(Response response) throws IOException {
        String responseLine = gsonFormatter.toJson(response);
        logger.debug("Sending response:{}", responseLine);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

    private static Response okResponse = JsonProtocolUtils.createOkResponse();

    private Response handleRequest(Request request) {
        switch(request.getType()){
            case LOG_IN:{
                logger.debug("Received login request: {}", request.getUser());
                UserDTO udto = request.getUser();
                //udto.setPassword(TextUtils.hashPassword(udto.getPassword()));
                try{
                    User user = server.login(DTOUtils.getFromDTO(udto), this);
                    return JsonProtocolUtils.createLoginResponse(user);
                }catch (NetworkServerException ex){
                    connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case ADD_REGISTRATION:{
                RegistrationDTO rdto = request.getRegistration();
                Registration registration = DTOUtils.getFromDTO(rdto);
                logger.debug("Received registration add request: {}", registration);
                try{
                    server.addRegistration(registration);
                    return okResponse;
                } catch (NetworkServerException ex){
                    //connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case ADD_KID: {
                KidDTO kdto = request.getKid();
                Kid k = DTOUtils.getFromDTO(kdto);
                logger.debug("Received kid add request: {}", k);
                try{
                    server.addKid(k);
                    return okResponse;
                }catch (NetworkServerException ex){
                    connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_REGISTRATIONS:{
                logger.debug("Received get registrations request");
                String name = request.getName();
                String ageGroup = request.getAgeGroup();
                try{
                    Registration[] registrations = server.getRegistrations(name, ageGroup).toArray(new Registration[0]);
                    return JsonProtocolUtils.createGetRegistrationsResponse(registrations);
                }catch (NetworkServerException ex){
                    //connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_CHALLENGES:{
                logger.debug("Received get challenges request");
                try{
                    Challenge[] challenges = server.getChallenges().toArray(new Challenge[0]);
                    return JsonProtocolUtils.createGetChallengesResponse(challenges);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_KID: {
                logger.debug("Received get kid request");
                try{
                    String name = request.getKid().getName();
                    String CNP = request.getKid().getCNP();
                    Kid kid = server.getKid(name, CNP);

                    return JsonProtocolUtils.createGetKidResponse(kid);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case LOG_OUT:{
                logger.debug("Logout request {}", request.getUser());
                UserDTO udto=request.getUser();
                User user=DTOUtils.getFromDTO(udto);
                try {
                    server.logout(user, this);
                    connected=false;
                    return okResponse;
                } catch (NetworkServerException e) {
                    return JsonProtocolUtils.createErrorResponse(e.getMessage());
                }
            }
            case GET_NR_REG_KID:{
                logger.debug("Received get nr registration request");
                Kid kid = DTOUtils.getFromDTO(request.getKid());
                try{
                    Integer count =  server.getNrRegistrations(kid);
                    return JsonProtocolUtils.createGetNrRegsResponse(count);
                } catch (NetworkServerException ex){
                    //connected=false;
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
            case GET_REG_COUNTS:{
                logger.debug("Received get nr registrations request");
                try{
                    Map<String, Long> counts = server.getRegistrationCounts();
                    return JsonProtocolUtils.createGetRegistrationCountsResponse(counts);
                }catch (NetworkServerException ex){
                    return JsonProtocolUtils.createErrorResponse(ex.getMessage());
                }
            }
        }
        return JsonProtocolUtils.createErrorResponse("Invalid");
    }
}

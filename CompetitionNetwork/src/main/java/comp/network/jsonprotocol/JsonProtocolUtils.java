package comp.network.jsonprotocol;

import comp.model.Challenge;
import comp.model.Kid;
import comp.model.Registration;
import comp.model.User;
import comp.network.dtos.DTOUtils;

import java.util.Map;

public class JsonProtocolUtils {
    public static Response createOkResponse() {
        Response response = new Response();
        response.setType(ResponseType.OK);
        return response;
    }
    public static Response createErrorResponse(String errorMessage) {
        Response response = new Response();
        response.setType(ResponseType.ERROR);
        response.setErrorMessage(errorMessage);
        return response;
    }
    public static Response createGetRegistrationsResponse(Registration[] registrations) {
        Response response = new Response();
        response.setType(ResponseType.GET_REGISTRATIONS);
        response.setRegistrations(DTOUtils.getFromDTO(registrations));
        return response;
    }
    public static Response createNewRegistrationResponse(Registration registration) {
        Response response = new Response();
        response.setType(ResponseType.ADD_REGISTRATION);
        response.setRegistration(DTOUtils.getFromDTO(registration));
        return response;
    }

    public static Request createLoginReguest(User user){
        Request request = new Request();
        request.setType(RequestType.LOG_IN);
        request.setUser(DTOUtils.getFromDTO(user));
        return request;
    }

    public static Request createGetRegistrationsRequest(String name, String ageGroup) {
        Request request = new Request();
        request.setType(RequestType.GET_REGISTRATIONS);
        if (name != null)
            request.setName(name);
        if (ageGroup != null)
            request.setAgeGroup(ageGroup);
        return request;
    }

    public static Request createAddRegistrationRequest(Registration registration) {
        Request request = new Request();
        request.setType(RequestType.ADD_REGISTRATION);
        request.setRegistration(DTOUtils.getFromDTO(registration));
        return request;
    }

    public static Request createAddKidRequest(Kid kid) {
        Request request = new Request();
        request.setType(RequestType.ADD_KID);
        request.setKid(DTOUtils.getFromDTO(kid));
        return request;
    }

    public static Request createLogoutRequest(User user) {
        Request request = new Request();
        request.setType(RequestType.LOG_OUT);
        request.setUser(DTOUtils.getFromDTO(user));
        return request;
    }

    public static Request createGetKidRequest(Kid kid) {
        Request request = new Request();
        request.setType(RequestType.GET_KID);
        request.setKid(DTOUtils.getFromDTO(kid));
        return request;
    }

    public static Response createGetKidResponse(Kid kid) {
        Response response = new Response();
        response.setType(ResponseType.GET_KID);
        response.setKid(kid);
        return response;
    }

    public static Response createLoginResponse(User user) {
        Response response = new Response();
        response.setUser(DTOUtils.getFromDTO(user));
        response.setType(ResponseType.LOG_IN);
        return response;
    }

    public static Request createGetChallengesRequest() {
        Request request = new Request();
        request.setType(RequestType.GET_CHALLENGES);
        return request;
    }

    public static Response createGetChallengesResponse(Challenge[] challenges) {
        Response response = new Response();
        response.setType(ResponseType.GET_CHALLENGES);
        response.setChallenges(DTOUtils.getFromDTO(challenges));
        return response;
    }

    public static Response createGetNrRegsResponse(Integer count) {
        Response response = new Response();
        response.setCount(count);
        response.setType(ResponseType.GET_NR_REGS);
        return response;
    }

    public static Request createGetNrRegsRequest(Kid k) {
        Request request = new Request();
        request.setType(RequestType.GET_NR_REG_KID);
        request.setKid(DTOUtils.getFromDTO(k));
        return request;
    }

    public static Request createGetRegistrationCountsRequest() {
        Request request = new Request();
        request.setType(RequestType.GET_REG_COUNTS);
        return request;
    }

    public static Response createGetRegistrationCountsResponse(Map<String, Long> counts) {
        Response response = new Response();
        response.setType(ResponseType.GET_REG_COUNTS);
        response.setCounts(DTOUtils.getFromDTO(counts));
        return response;
    }

    public static Response createAddedRegistrationResponse(Registration[] registrations, Map<String, Long> counts) {
        Response response = new Response();
        response.setType(ResponseType.ADDED_REGISTRATION);
        response.setRegistrations(DTOUtils.getFromDTO(registrations));
        response.setCounts(DTOUtils.getFromDTO(counts));
        return response;
    }
}

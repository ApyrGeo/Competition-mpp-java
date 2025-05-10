package comp.network.protobuff;

import comp.network.protobuff.protocol.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProtocolUtils {
    public static Response createOkResponse() {
        Response response = Response.newBuilder()
                .setType(Response.ResponseType.OK)
                .build();
        return response;
    }
    public static Response createErrorResponse(String errorMessage) {
        Response response = Response.newBuilder()
                .setType(Response.ResponseType.ERROR)
                .setErrorMessage(errorMessage)
                .build();
        return response;
    }

    public static Response createGetRegistrationsResponse(comp.model.Registration[] registrations){
        Response.Builder response = Response.newBuilder()
                .setType(Response.ResponseType.GET_REGISTRATIONS);

        for (comp.model.Registration reg : registrations) {

            Registration rdto = Registration.newBuilder()
                    .setId(IntPair.newBuilder()
                            .setFirst(reg.getChallenge().getId())
                            .setSecond(reg.getKid().getId())
                            .build())
                    .setChallenge(ProtoUtils.getProto(reg.getChallenge()))
                    .setKid(ProtoUtils.getProto(reg.getKid()))
                    .build();

            response.addRegistrations(rdto);
        }

        return response.build();
    }

    public static Response createNewRegistrationResponse(comp.model.Registration reg){
        return Response.newBuilder()
                .setType(Response.ResponseType.ADD_REGISTRATION)
                .setRegistration(ProtoUtils.getProto(reg))
                .build();
    }

    public static Request createLoginReguest(comp.model.hibernate.User user){
        return Request.newBuilder()
                .setType(Request.RequestType.LOG_IN)
                .setUser(ProtoUtils.getProto(user))
                .build();

    }
    public static Request createGetRegistrationsRequest(String name, String ageGroup) {
        Request.Builder request = Request.newBuilder()
                .setType(Request.RequestType.GET_REGISTRATIONS);

        if(name != null)
            request.setName(name);
        if(ageGroup != null)
            request.setAgeGroup(ageGroup);

        return request.build();
    }
    public static Request createAddRegistrationRequest(comp.model.Registration reg){
        return Request.newBuilder()
                .setType(Request.RequestType.ADD_REGISTRATION)
                .setRegistration(ProtoUtils.getProto(reg))
                .build();
    }

    public static Request createAddKidRequest(comp.model.hibernate.Kid kid){

        return Request.newBuilder()
                .setType(Request.RequestType.ADD_KID)
                .setKid(ProtoUtils.getProto(kid))
                .build();
    }

    public static Request createLogoutRequest(comp.model.hibernate.User user) {
        return Request.newBuilder()
                .setType(Request.RequestType.LOG_OUT)
                .setUser(ProtoUtils.getProto(user))
                .build();
    }

    public static Request createGetKidRequest(comp.model.hibernate.Kid kid) {
        return Request.newBuilder()
                .setType(Request.RequestType.GET_KID)
                .setKid(ProtoUtils.getProto(kid))
                .build();
    }

    public static Response createGetKidResponse(comp.model.hibernate.Kid kid) {
        return Response.newBuilder()
                .setType(Response.ResponseType.GET_KID)
                .setKid(ProtoUtils.getProto(kid))
                .build();
    }

    public static Response createLoginResponse(comp.model.hibernate.User user) {
        return Response.newBuilder()
                .setType(Response.ResponseType.LOG_IN)
                .setUser(ProtoUtils.getProto(user))
                .build();
    }

    public static Request createGetChallengesRequest() {
        return Request.newBuilder()
                .setType(Request.RequestType.GET_CHALLENGES)
                .build();
    }

    public static Response createGetChallengesResponse(comp.model.Challenge[] challenges) {
        Response.Builder response = Response.newBuilder()
                .setType(Response.ResponseType.GET_CHALLENGES);

        for (comp.model.Challenge c : challenges) {
            response.addChallenges(ProtoUtils.getProto(c));
        }

        return response.build();
    }

    public static Response createGetNrRegsResponse(Integer count) {
        return Response.newBuilder()
                .setType(Response.ResponseType.GET_NR_REGS)
                .setCount(count)
                .build();
    }

    public static Request createGetNrRegsRequest(comp.model.hibernate.Kid k) {
        return Request.newBuilder()
                .setType(Request.RequestType.GET_NR_REG_KID)
                .setKid(ProtoUtils.getProto(k))
                .build();
    }

    public static Request createGetRegistrationCountsRequest() {
        return Request.newBuilder()
                .setType(Request.RequestType.GET_REG_COUNTS)
                .build();
    }

    public static Response createGetRegistrationCountsResponse(Map<String, Long> counts) {
        Response.Builder response = Response.newBuilder()
                .setType(Response.ResponseType.GET_REG_COUNTS);

        for (Map.Entry<String, Long> entry : counts.entrySet()) {

            response.addCounts(ProtoUtils.getProto(entry));
        }

        return response.build();
    }

    public static Response createAddedRegistrationResponse(comp.model.Registration[] registrations, Map<String, Long> counts) {
        Response.Builder response = Response.newBuilder()
                .setType(Response.ResponseType.ADDED_REGISTRATION);

        for (comp.model.Registration reg : registrations) {
            response.addRegistrations(ProtoUtils.getProto(reg));
        }

        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            response.addCounts(ProtoUtils.getProto(entry));
        }
        return response.build();
    }




}

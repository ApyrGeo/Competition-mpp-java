package comp.network.protobuff;

import comp.network.protobuff.protocol.*;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import io.grpc.stub.StreamObserver;


import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

public class GRPCService extends CompetitionServiceGrpc.CompetitionServiceImplBase implements ICompetitionObserver {

    private ICompetitionService _service;
    private Map<Long, StreamObserver<Response>> notificationWriter = new ConcurrentHashMap<>();

    public GRPCService(ICompetitionService service) {
        this._service = service;
    }

    @Override
    public void login(User request, StreamObserver<Response> responseObserver) {
        try{
            comp.model.hibernate.User user = _service.login(ProtoUtils.getFromProto(request), this);
            responseObserver.onNext(ProtocolUtils.createLoginResponse(user));
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void logout(User request, StreamObserver<Response> responseObserver) {
        try{
            _service.logout(ProtoUtils.getFromProto(request), this);
            System.out.println("Logout " + request.getId());
            var s = notificationWriter.remove((long)request.getId());
            s.onCompleted();
            responseObserver.onNext(ProtocolUtils.createOkResponse());
        }catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void getChallenges(Request request, StreamObserver<Response> responseObserver) {
        try{
            comp.model.Challenge[] challenges = _service.getChallenges().toArray(new comp.model.Challenge[0]);
            responseObserver.onNext(ProtocolUtils.createGetChallengesResponse(challenges));
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void getRegistrations(Request request, StreamObserver<Response> responseObserver) {
        try{
            comp.model.Registration[] registrations = _service.getRegistrations(request.getName(), request.getAgeGroup()).toArray(new comp.model.Registration[0]);
            responseObserver.onNext(ProtocolUtils.createGetRegistrationsResponse(registrations));
        }catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void getRegistrationsCounts(Request request, StreamObserver<Response> responseObserver) {
        try{
            Map<String, Long> counts = _service.getRegistrationCounts();
            responseObserver.onNext(ProtocolUtils.createGetRegistrationCountsResponse(counts));
        }catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void getKid(Kid request, StreamObserver<Response> responseObserver) {
        try{
            comp.model.hibernate.Kid kid = _service.getKid(request.getName(), request.getCNP());
            responseObserver.onNext(ProtocolUtils.createGetKidResponse(kid));
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void addKid(Kid request, StreamObserver<Response> responseObserver) {
        try{
            _service.addKid(ProtoUtils.getFromProto(request));
            responseObserver.onNext(ProtocolUtils.createOkResponse());
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void addRegistration(Registration request, StreamObserver<Response> responseObserver) {
        try{
            _service.addRegistration(ProtoUtils.getFromProto(request));
            responseObserver.onNext(ProtocolUtils.createOkResponse());
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }

    @Override
    public void getNrRegistrations(Kid request, StreamObserver<Response> responseObserver) {
        try{
            Integer count = _service.getNrRegistrations(ProtoUtils.getFromProto(request));
            responseObserver.onNext(ProtocolUtils.createGetNrRegsResponse(count));
        } catch (CompetitionException e){
            responseObserver.onNext(ProtocolUtils.createErrorResponse(e.getMessage()));
        }
        responseObserver.onCompleted();
    }



    @Override
    public void addedRegistration(comp.model.Registration[] registrations, Map<String, Long> counts) {

        Response res = ProtocolUtils.createAddedRegistrationResponse(registrations, counts);
        if (notificationWriter != null) {
            notificationWriter.forEach((k,v) -> {
                try {
                    v.onNext(res);
                } catch (CompletionException e) {
                    System.out.println("Error notifying client " + k + " " + e.getMessage());
                }
            });
        }
    }

    @Override
    public void subscribeAddedRegistration(Request request, StreamObserver<Response> responseObserver) {
        this.notificationWriter.put((long) request.getUser().getId(), responseObserver);
    }


}

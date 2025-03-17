package mpp;

import mpp.domain.*;
import mpp.repository.DB.ChallengeDBRepository;
import mpp.repository.DB.KidDBRepository;
import mpp.repository.DB.RegistrationDBRepository;
import mpp.repository.DB.UserDBRepository;

import java.io.FileInputStream;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        Properties dbProps = new Properties();
        try{
            dbProps.load(new FileInputStream("db.properties"));
        }catch(Exception e){
            System.out.println("Cannot find db.properties " + e);
        }
        UserDBRepository userDBRepository = new UserDBRepository(dbProps);
        KidDBRepository kidDBRepository = new KidDBRepository(dbProps);
        ChallengeDBRepository challengeDBRepository = new ChallengeDBRepository(dbProps);
        RegistrationDBRepository registrationDBRepository = new RegistrationDBRepository(dbProps);
        kidDBRepository.getAll().forEach(System.out::println);
    }
}
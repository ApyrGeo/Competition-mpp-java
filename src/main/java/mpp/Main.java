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
        userDBRepository.getAll().forEach(System.out::println);

        KidDBRepository kidDBRepository = new KidDBRepository(dbProps);
        kidDBRepository.getAll().forEach(System.out::println);

        ChallengeDBRepository challengeDBRepository = new ChallengeDBRepository(dbProps);
        challengeDBRepository.getAll().forEach(System.out::println);

        RegistrationDBRepository registrationDBRepository = new RegistrationDBRepository(dbProps);
        registrationDBRepository.getAll().forEach(System.out::println);
    }
}
module Project.Java.CompetitionPersistance.main {
    requires org.apache.logging.log4j;
    requires java.sql; requires Project.Java.CompetitionModel.main;
    exports comp.persistance;
}
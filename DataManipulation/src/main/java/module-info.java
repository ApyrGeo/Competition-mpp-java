module DataManipulation {
    requires org.apache.logging.log4j;
    requires java.sql;
    exports mpp.service;
    exports mpp.domain;
    exports mpp.utils.exceptions;
    exports mpp.repository;
    exports mpp.repository.DB;
}
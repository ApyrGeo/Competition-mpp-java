module DataManipulation {
    requires org.apache.logging.log4j;
    requires java.sql;
    exports mpp.service;
    exports mpp.domain;
    exports mpp.utils.exceptions;
}
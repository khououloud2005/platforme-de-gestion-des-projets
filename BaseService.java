package services;


public abstract class BaseService {

    // Constructeur protégé
    protected BaseService() {
        // Peut être utilisé par les sous-classes
    }

    // MÉTHODE ABSTRAITE
    protected abstract void initialize();


}

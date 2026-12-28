package fr.drvm.armorplus.creation;

/** Refus à expliquer au joueur : {@link #messageKey} est une clé de la section {@code messages} de la configuration. */
public final class CreationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String messageKey;

    CreationException(String messageKey) {
        super(messageKey, null, false, false);
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return messageKey;
    }
}

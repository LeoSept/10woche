package zugang;

import static zugang.network.Action.ENTER;
import static zugang.network.Action.LEAVE;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import zugang.authinfo.Id;
import zugang.authinfo.Person;
import zugang.database.PersonenRepository;
import zugang.network.Netzwerk;
import zugang.network.ZugangspunktSyncEvent;
import zugang.scanner.Scanner;

public class Zugangspunkt {

  private final Map<Id, Person> personenImBereich = new HashMap<>();

  private final Netzwerk net;
  private final Scanner scanner;
  private final List<Id> berechtigtePersonen;
  private final PersonenRepository db;

  public Zugangspunkt(Netzwerk net, Scanner scanner, List<Id> berechtigtePersonen,
                      PersonenRepository db) {
    this.net = net;
    this.scanner = scanner;
    this.berechtigtePersonen = berechtigtePersonen;
    this.db = db;
  }

  class NetzwerkReceive implements Runnable {

    @Override
    public void run() {
      while (true) {
        if (net.readyToReceive()) {
          ZugangspunktSyncEvent event = net.receiveMessageBlocking();
          Id id = event.id();
          if (event.action() == LEAVE) {
            personenImBereich.remove(id);
          } else {
            personenImBereich.put(id, db.getPersonForId(id).get());
          }
        }
      }
    }
  }

  public void start() {
    new Thread(new NetzwerkReceive()).start();

    while (true) {
      scanner.waitForPerson();
      if (!scanner.personWantsToEnter()) {
        processLeave();
      } else {
        processEnter();
      }
    }
  }

  private void processLeave() {
    net.getLock();
    try {
      if (scanner.scanId()) {
        Id id = scanner.getId();
        scanner.allowLeave();
        personenImBereich.remove(id);
        net.broadcastEvent(new ZugangspunktSyncEvent(LEAVE, id));
        scanner.allowLeave();
      } else {
        scanner.allowAccess(); // timeout beim Scan, nach innen öffnen
      }
    } finally {
      net.releaseLock();
    }
  }

  public void testProcessEnter() {
    processEnter();
  }
  public void setPersonenImBereich(Map<Id, Person> personenImBereich) {
    this.personenImBereich.clear();
    this.personenImBereich.putAll(personenImBereich);
  }

  private void processEnter() {
    boolean ausweisGelesen = scanner.scanId();
    if (!ausweisGelesen) {
      scanner.rejectAccess("Kein Ausweis gelesen");
      return;
    }
    boolean bildAufgenommen = scanner.takePicture();
    if (!bildAufgenommen) {
      scanner.rejectAccess("Kein Foto aufgenommen");
      return;
    }

    Optional<Person> optinalPerson = db.getPersonForId(scanner.getId());
    if (optinalPerson.isEmpty()) {
      scanner.rejectAccess("Keine Informationen zur Person gespeichert");
      return;
    }

    Person person = optinalPerson.get();

    if (!person.biometricMatch(scanner.getScannedBiometricData()) |
        personenImBereich.containsKey(person.id())) {
      scanner.sendAlert();
      return;
    }

    if (berechtigtePersonen.contains(person.id())) {
      zugangGestatten(person);
    } else {
      scanner.sendAlert();
    }

  }

  private void zugangGestatten(Person person) {
    net.getLock();
    try {
      personenImBereich.put(person.id(), person);
      scanner.allowAccess();
      net.broadcastEvent(new ZugangspunktSyncEvent(ENTER, person.id()));
    } finally {
      net.releaseLock();
    }
  }

}

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atMostOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import zugang.Zugangspunkt;
import zugang.authinfo.Id;
import zugang.authinfo.Person;
import zugang.database.PersonenRepository;
import zugang.network.Netzwerk;
import zugang.scanner.Scanner;

public class TestZugangspunkt {
  @Test
  @DisplayName("kein Zugang ohne gescannte ID")
  public void test() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(false);
    when(stubScanner.takePicture()).thenReturn(true);


    //ACHTUNG LOD
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));

    when(fakePerson.biometricMatch(any())).thenReturn(true);

    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();

  }

  @Test
  @DisplayName("kein Zugang ohne Foto")
  public void test2() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(true);
    when(stubScanner.takePicture()).thenReturn(false);

    //ACHTUNG LOD. Was wäre, wenn nach einer validen Person kontrolliert wird? RuntimeException?
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));
    when(fakePerson.biometricMatch(any())).thenReturn(true);


    //ACHTUNG IMPLEMENTIERUNG WIRD GETESTET
//    HashMap<Id, Person> fakePersonenImBereich = new HashMap<>();
//    fakePersonenImBereich.put(fakeId, fakePerson);
//    zugangspunkt.setPersonenImBereich(fakePersonenImBereich);

    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();

  }
  @Test
  @DisplayName("kein Zugang ohne Datenbankeintrag der Person")
  public void test3() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(true);
    when(stubScanner.takePicture()).thenReturn(true);

    //ACHTUNG LOD. Was wäre, wenn nach einer validen Person kontrolliert wird? RuntimeException?
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.empty());


    //ACHTUNG IMPLEMENTIERUNG WIRD GETESTET
//    HashMap<Id, Person> fakePersonenImBereich = new HashMap<>();
//    fakePersonenImBereich.put(fakeId, fakePerson);
//    zugangspunkt.setPersonenImBereich(fakePersonenImBereich);

    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();

  }
  @Test
  @DisplayName("kein Zugang ohne biometrisches Match")
  public void test4() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(true);
    when(stubScanner.takePicture()).thenReturn(true);


    //ACHTUNG LOD
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));

    when(fakePerson.biometricMatch(any())).thenReturn(false);


    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();

  }
  @Test
  @DisplayName("kein Zugang + Alarm, falls man erneut betritt")
  public void test5() {
    //Arrange
    Scanner scanner = mock(Scanner.class);
    when(scanner.scanId()).thenReturn(true);
    when(scanner.takePicture()).thenReturn(true);


    //ACHTUNG LOD
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));

    when(fakePerson.biometricMatch(any())).thenReturn(true);

    //ACHTUNG IMPLEMENTIERUNG WIRD GETESTET
    Id fakeId = new Id();
    HashMap<Id, Person> fakePersonenImBereich = new HashMap<>();
    fakePersonenImBereich.put(fakeId, fakePerson);
    when(fakePerson.id()).thenReturn(fakeId);


    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, scanner, berechtigtePersonen, db);
    zugangspunkt.setPersonenImBereich(fakePersonenImBereich);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();
    verify(scanner).sendAlert();
  }
  @Test
  @DisplayName("kein Zugang + Alarm, falls man nicht auf der berechtigten Liste steht")
  public void test6() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(true);
    when(stubScanner.takePicture()).thenReturn(true);

    //ACHTUNG LOD. Was wäre, wenn nach einer validen Person kontrolliert wird? RuntimeException?
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));
    when(fakePerson.biometricMatch(any())).thenReturn(true);


    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(false);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, never()).getLock();
    verify(net, never()).broadcastEvent(any());
    verify(net, never()).releaseLock();
    verify(stubScanner).sendAlert();

  }

  @Test
  @DisplayName("Zugang max 1 mal gewährt & Event Broadcast max 1 mal, falls alles glatt läuft")
  public void test7() {
    //Arrange

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(true);
    when(stubScanner.takePicture()).thenReturn(true);

    //ACHTUNG LOD. Was wäre, wenn nach einer validen Person kontrolliert wird? RuntimeException?
    Person fakePerson = mock(Person.class);
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));
    when(fakePerson.biometricMatch(any())).thenReturn(true);


    List<Id> berechtigtePersonen = mock(List.class);
    when(berechtigtePersonen.contains(any())).thenReturn(true);

    Netzwerk net = mock(Netzwerk.class);

    Zugangspunkt zugangspunkt = new Zugangspunkt(net, stubScanner, berechtigtePersonen, db);

    //Act
    zugangspunkt.testProcessEnter();

    //Assert
    verify(net, atMostOnce()).broadcastEvent(any());
    verify(net, atMostOnce()).releaseLock();

  }
}

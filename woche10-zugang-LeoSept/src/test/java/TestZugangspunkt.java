import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
import zugang.scanner.Scanner;

public class TestZugangspunkt {
  @Test
  @DisplayName("Id nicht gescannt. Zugang wird verweigert")
  public void test() {
    //Arrange
    HashMap<Id, Person> fakePersonenImBereich = new HashMap<>();

    Person fakePerson = mock(Person.class);
    when(fakePerson.biometricMatch(any())).thenReturn(true);

    Id fakeId = mock(Id.class);
    List<Id> berechtigtePersonen = List.of(fakeId);

    //ACHTUNG LOD
    PersonenRepository db = mock(PersonenRepository.class);
    when(db.getPersonForId(any())).thenReturn(Optional.of(fakePerson));

    Scanner stubScanner = mock(Scanner.class);
    when(stubScanner.scanId()).thenReturn(false);
    when(stubScanner.takePicture()).thenReturn(true);




    Zugangspunkt zugangspunkt = new Zugangspunkt();
  }
}

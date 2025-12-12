import java.io.*;
import java.util.*;

public class Tasks {

	// ===== Globale Daten für Aufgabe 2 =====

	// Summe aller geschätzten Stunden
	static int sumEstimatedHours = 0;

	// Beschreibung der aktuell gelesenen Aufgabe
	static String currentDescription = null;

	// Person -> Liste von Aufgabenbeschreibungen
	static Map<String, List<String>> personToTasks = new LinkedHashMap<>();

	// aktuelle Beschreibung setzen
	static void setDescription(String desc) {
		currentDescription = desc;
	}

	// Stunden addieren
	static void addHours(String hoursText) {
		try {
			int h = Integer.parseInt(hoursText);
			sumEstimatedHours += h;
		} catch (NumberFormatException e) {
			// ignorieren
		}
	}

	// Person der aktuellen Aufgabe zuordnen
	static void registerPerson(String name) {
		if (name == null || name.isEmpty()) return;
		if (currentDescription == null || currentDescription.isEmpty()) return;

		List<String> list = personToTasks.get(name);
		if (list == null) {
			list = new ArrayList<>();
			personToTasks.put(name, list);
		}
		if (!list.contains(currentDescription)) {
			list.add(currentDescription);
		}
	}

	// Datum prüfen
	static void checkDate(String s) {
		boolean valid = true;
		try {
			if (s.length() != 10 || s.charAt(2) != '.' || s.charAt(5) != '.') {
				valid = false;
			} else {
				int day   = Integer.parseInt(s.substring(0, 2));
				int month = Integer.parseInt(s.substring(3, 5));
				int year  = Integer.parseInt(s.substring(6, 10)); // nur der Vollständigkeit halber

				if (month < 1 || month > 12) valid = false;
				else {
					int maxDay;
					switch (month) {
						case 1: case 3: case 5: case 7: case 8: case 10: case 12:
							maxDay = 31; break;
						case 4: case 6: case 9: case 11:
							maxDay = 30; break;
						case 2:
							maxDay = 29; break; // einfache Regel
						default:
							maxDay = 31; break;
					}
					if (day < 1 || day > maxDay) valid = false;
				}
			}
		} catch (Exception e) {
			valid = false;
		}

		if (!valid) {
			System.out.println(s + " ist kein gueltiges Datum.");
		}
	}

	// Statistik (Summe + Personenlisten) ausgeben
	static void printStatistics() {
		System.out.println("Sum estimated hours: " + sumEstimatedHours);
		System.out.println();

		for (Map.Entry<String, List<String>> entry : personToTasks.entrySet()) {
			String person = entry.getKey();
			List<String> tasks = entry.getValue();
			System.out.print(person + ": ");
			for (int i = 0; i < tasks.size(); i++) {
				if (i > 0) System.out.print(", ");
				System.out.print(tasks.get(i));
			}
			System.out.println();
		}
		System.out.println();
	}

	// ==== Main bleibt fast wie in der Vorlage ====
	public static void main (String[] args) throws FileNotFoundException {
		String file = args[0];

		try {
			System.setOut(new PrintStream(new FileOutputStream("MyTasksStatistics.txt"), true, "UTF-8"));
		}
		catch (UnsupportedEncodingException e) {
			System.setOut(new PrintStream(new FileOutputStream("MyTasksStatistics.txt")));
		}

		Scanner scanner = new Scanner(file);
		Parser parser = new Parser(scanner);
		parser.Parse();

		// Fehleranzahl wie bisher
		System.out.println(parser.errors.count + " errors detected");
	}
}

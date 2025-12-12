

public class Parser {
	public static final int _EOF = 0;
	public static final int _number = 1;
	public static final int _word = 2;
	public static final int _date = 3;
	public static final int maxT = 18;

	static final boolean _T = true;
	static final boolean _x = false;
	static final int minErrDist = 2;

	public Token t;    // last recognized token
	public Token la;   // lookahead token
	int errDist = minErrDist;
	
	public Scanner scanner;
	public Errors errors;

	

	public Parser(Scanner scanner) {
		this.scanner = scanner;
		errors = new Errors();
	}

	void SynErr (int n) {
		if (errDist >= minErrDist) errors.SynErr(la.line, la.col, n);
		errDist = 0;
	}

	public void SemErr (String msg) {
		if (errDist >= minErrDist) errors.SemErr(t.line, t.col, msg);
		errDist = 0;
	}
	
	void Get () {
		for (;;) {
			t = la;
			la = scanner.Scan();
			if (la.kind <= maxT) {
				++errDist;
				break;
			}

			la = t;
		}
	}
	
	void Expect (int n) {
		if (la.kind==n) Get(); else { SynErr(n); }
	}
	
	boolean StartOf (int s) {
		return set[s][la.kind];
	}
	
	void ExpectWeak (int n, int follow) {
		if (la.kind == n) Get();
		else {
			SynErr(n);
			while (!StartOf(follow)) Get();
		}
	}
	
	boolean WeakSeparator (int n, int syFol, int repFol) {
		int kind = la.kind;
		if (kind == n) { Get(); return true; }
		else if (StartOf(repFol)) return false;
		else {
			SynErr(n);
			while (!(set[syFol][kind] || set[repFol][kind] || set[0][kind])) {
				Get();
				kind = la.kind;
			}
			return StartOf(syFol);
		}
	}
	
	void Tasks() {
		Expect(4);
		Task();
		while (la.kind == 5) {
			Get();
			Task();
		}
		Expect(6);
		Tasks.printStatistics();
		
	}

	void Task() {
		Expect(7);
		TaskDescription();
		Expect(8);
		Date();
		Expect(8);
		EstimatedHours();
		Expect(8);
		Lead();
		Expect(8);
		if (la.kind == 16) {
			Contributors();
		}
		if (la.kind == 17) {
			Subtasks();
		}
		Expect(9);
	}

	void TaskDescription() {
		Expect(10);
		String desc = Description();
		Tasks.setDescription(desc);
		
	}

	void Date() {
		Expect(11);
		Expect(3);
		Tasks.checkDate(t.val);
		
	}

	void EstimatedHours() {
		Expect(12);
		Expect(13);
		Expect(14);
		Expect(1);
		Tasks.addHours(t.val);
		
	}

	void Lead() {
		Expect(15);
		String name = Person();
		Tasks.registerPerson(name);
		
	}

	void Contributors() {
		Expect(16);
		if (la.kind == 2) {
			String name = Person();
			Tasks.registerPerson(name);
			
			while (la.kind == 5) {
				Get();
				String more = Person();
				Tasks.registerPerson(more);
				
			}
		}
		Expect(8);
	}

	void Subtasks() {
		Expect(17);
		if (la.kind == 2) {
			String d = Description();
			while (la.kind == 5) {
				Get();
				String d2 = Description();
			}
		}
		Expect(8);
	}

	String  Description() {
		String  text;
		Expect(2);
		text = t.val;
		
		while (la.kind == 2) {
			Get();
			text = text + " " + t.val;
			
		}
		return text;
	}

	String  Person() {
		String  name;
		Expect(2);
		name = t.val;
		
		Expect(2);
		name = name + " " + t.val;
		
		while (la.kind == 2) {
			Get();
			name = name + " " + t.val;
			
		}
		return name;
	}



	public void Parse() {
		la = new Token();
		la.val = "";		
		Get();
		Tasks();
		Expect(0);

	}

	private static final boolean[][] set = {
		{_T,_x,_x,_x, _x,_x,_x,_x, _x,_x,_x,_x, _x,_x,_x,_x, _x,_x,_x,_x}

	};
} // end Parser


class Errors {
	public int count = 0;                                    // number of errors detected
	public java.io.PrintStream errorStream = System.out;     // error messages go to this stream
	public String errMsgFormat = "-- line {0} col {1}: {2}"; // 0=line, 1=column, 2=text
	
	protected void printMsg(int line, int column, String msg) {
		StringBuffer b = new StringBuffer(errMsgFormat);
		int pos = b.indexOf("{0}");
		if (pos >= 0) { b.delete(pos, pos+3); b.insert(pos, line); }
		pos = b.indexOf("{1}");
		if (pos >= 0) { b.delete(pos, pos+3); b.insert(pos, column); }
		pos = b.indexOf("{2}");
		if (pos >= 0) b.replace(pos, pos+3, msg);
		errorStream.println(b.toString());
	}
	
	public void SynErr (int line, int col, int n) {
		String s;
		switch (n) {
			case 0: s = "EOF expected"; break;
			case 1: s = "number expected"; break;
			case 2: s = "word expected"; break;
			case 3: s = "date expected"; break;
			case 4: s = "\"{\" expected"; break;
			case 5: s = "\",\" expected"; break;
			case 6: s = "\"}\" expected"; break;
			case 7: s = "\"(\" expected"; break;
			case 8: s = "\";\" expected"; break;
			case 9: s = "\")\" expected"; break;
			case 10: s = "\"Description:\" expected"; break;
			case 11: s = "\"Date:\" expected"; break;
			case 12: s = "\"Hours\" expected"; break;
			case 13: s = "\"-\" expected"; break;
			case 14: s = "\"estimated:\" expected"; break;
			case 15: s = "\"Lead:\" expected"; break;
			case 16: s = "\"Contributors:\" expected"; break;
			case 17: s = "\"Subtasks:\" expected"; break;
			case 18: s = "??? expected"; break;
			default: s = "error " + n; break;
		}
		printMsg(line, col, s);
		count++;
	}

	public void SemErr (int line, int col, String s) {	
		printMsg(line, col, s);
		count++;
	}
	
	public void SemErr (String s) {
		errorStream.println(s);
		count++;
	}
	
	public void Warning (int line, int col, String s) {	
		printMsg(line, col, s);
	}
	
	public void Warning (String s) {
		errorStream.println(s);
	}
} // Errors


class FatalError extends RuntimeException {
	public static final long serialVersionUID = 1L;
	public FatalError(String s) { super(s); }
}

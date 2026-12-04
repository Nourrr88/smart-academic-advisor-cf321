import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;
import org.semanticweb.owlapi.expression.ShortFormEntityChecker;
import org.semanticweb.owlapi.util.*;
import org.semanticweb.owlapi.util.mansyntax.ManchesterOWLSyntaxParser;
import org.semanticweb.owlapi.profiles.OWL2DLProfile;
import org.semanticweb.owlapi.reasoner.*;
import org.semanticweb.HermiT.ReasonerFactory;
public class AdvisorCheck {
  static final String NS="https://example.org/cf321/smart-academic-advisor#";
  static final String[][] QUERIES={
    {"All candidates inferred eligible","EligibleCandidate","Karim_DiscreteMath|Karim_ProgrammingI|Mina_DataStructures|Sara_ProgrammingII","Karim_DiscreteMath|Karim_ProgrammingI|Mina_DataStructures|Mina_IntroAI|Sara_ProgrammingII"},
    {"Mina recommendations","EligibleCandidate and (hasStudent value Mina)","Mina_DataStructures","Mina_DataStructures|Mina_IntroAI"},
    {"Introduction to AI candidates inferred eligible","EligibleForIntroAI","NONE","Mina_IntroAI"},
    {"Programming II candidates inferred eligible","EligibleForProgrammingII","Sara_ProgrammingII","Sara_ProgrammingII"},
    {"Sara multi-prerequisite candidate is not inferred","EligibleForIntroAI and (hasStudent value Sara)","NONE","NONE"},
    {"Mina has recorded both Intro AI prerequisites","Student and (completedCourse value ProgrammingII) and (completedCourse value DiscreteMath)","NONE","Mina"},
    {"Karim no-prerequisite candidate","EligibleForProgrammingI and (hasStudent value Karim)","Karim_ProgrammingI","Karim_ProgrammingI"},
    {"Karim Programming II is not inferred without positive completion","EligibleForProgrammingII and (hasStudent value Karim)","NONE","NONE"}
  };
  static void demand(boolean ok,String message){if(!ok) throw new IllegalStateException(message);}
  static String csv(String s){return "\""+s.replace("\"","\"\"")+"\"";}
  static void test(String f,int version) throws Exception {
    OWLOntologyManager m=OWLManager.createOWLOntologyManager();
    OWLOntology o=m.loadOntologyFromOntologyDocument(new File(f));
    var profile=new OWL2DLProfile().checkOntology(o);
    demand(profile.isInProfile(),profile.toString());
    var asserted=o.getAxioms(AxiomType.CLASS_ASSERTION);
    demand(asserted.stream().noneMatch(a->a.getClassExpression().toString().contains("Eligible")),"Eligibility must not be asserted");
    demand(asserted.size()==18,"Expected 3 students, 5 courses and 10 named candidates");
    OWLReasoner r=new ReasonerFactory().createReasoner(o);
    demand(r.isConsistent(),"Inconsistent ontology");
    r.precomputeInferences(InferenceType.CLASS_HIERARCHY,InferenceType.CLASS_ASSERTIONS);
    demand(r.getUnsatisfiableClasses().getEntitiesMinusBottom().isEmpty(),"Unexpected unsatisfiable named classes");
    var provider=new BidirectionalShortFormProviderAdapter(m,Collections.singleton(o),new SimpleShortFormProvider());
    String phase=version==0?"baseline":"after";
    for(String[] q:QUERIES){
      ManchesterOWLSyntaxParser p=OWLManager.createManchesterParser();
      p.setDefaultOntology(o); p.setOWLEntityChecker(new ShortFormEntityChecker(provider)); p.setStringToParse(q[1]);
      String actual=r.getInstances(p.parseClassExpression(),false).getFlattened().stream().map(x->x.getIRI().getShortForm()).sorted().collect(Collectors.joining("|"));
      if(actual.isEmpty())actual="NONE";
      String expected=q[2+version];
      System.out.println(String.join(",",csv(phase),csv(q[0]),csv(q[1]),csv(expected),csv(actual),csv(actual.equals(expected)?"PASS":"FAIL")));
      demand(actual.equals(expected),phase+" "+q[1]+": expected "+expected+", got "+actual);
    }
    var d=m.getOWLDataFactory();
    var karim=d.getOWLNamedIndividual(IRI.create(NS+"Karim_ProgrammingII"));
    var eligible=d.getOWLClass(IRI.create(NS+"EligibleForProgrammingII"));
    demand(!r.isEntailed(d.getOWLClassAssertionAxiom(d.getOWLObjectComplementOf(eligible),karim)),"Missing info must not imply ineligible");
    r.dispose();
    provider.dispose();
  }
  public static void main(String[] args) throws Exception {
    System.err.println("HermiT reasoner: "+ReasonerFactory.class.getProtectionDomain().getCodeSource().getLocation().getPath().replaceAll(".*/",""));
    System.out.println("scenario,test,manchester_query,expected_instances,actual_instances,result");
    test(args[0],0); test(args[1],1);
    var m=OWLManager.createOWLOntologyManager();
    var a=m.loadOntologyFromOntologyDocument(new File(args[0]));
    var b=m.loadOntologyFromOntologyDocument(new File(args[1]));
    var before=a.getLogicalAxioms();
    var after=b.getLogicalAxioms();
    var delta=new HashSet<>(after);delta.removeAll(before);
    demand(after.containsAll(before)&&delta.size()==1,"Expected exactly one added logical axiom");
    var d=m.getOWLDataFactory();
    demand(delta.contains(d.getOWLObjectPropertyAssertionAxiom(d.getOWLObjectProperty(IRI.create(NS+"completedCourse")),d.getOWLNamedIndividual(IRI.create(NS+"Mina")),d.getOWLNamedIndividual(IRI.create(NS+"DiscreteMath")))),"Wrong demo fact");
    System.err.println("PASS: OWL 2 DL profile, consistency, no unsatisfiable named classes, 16 query comparisons, open-world check, and exact scenario delta.");
  }
}



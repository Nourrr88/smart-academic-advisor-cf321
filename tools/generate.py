from pathlib import Path
from xml.etree import ElementTree as E
import csv, json, copy

root=Path(__file__).resolve().parents[1]
sample=json.loads((root/'data'/'sample.json').read_text(encoding='utf-8-sig'))
base='https://example.org/cf321/smart-academic-advisor'
iri=base+'#'
ns={'rdf':'http://www.w3.org/1999/02/22-rdf-syntax-ns#','rdfs':'http://www.w3.org/2000/01/rdf-schema#','owl':'http://www.w3.org/2002/07/owl#','a':iri}
for k,v in ns.items(): E.register_namespace(k,v)
def t(label):
    p,n=label.split(':',1);return '{'+ns[p]+'}'+n
def item(parent,label,about=None,resource=None,content=None,attrs=None):
    e=E.SubElement(parent,t(label),attrs or {})
    if about is not None:e.set(t('rdf:about'),about)
    if resource is not None:e.set(t('rdf:resource'),resource)
    if content is not None:e.text=content
    return e
def restriction(parent, prop, kind, value):
    r=item(parent,'owl:Restriction')
    item(r,'owl:onProperty',resource=iri+prop)
    if isinstance(value,str): item(r,'owl:'+kind,resource=iri+value)
    else:
        v=item(r,'owl:'+kind)
        intersect(v,value)
def intersect(parent,expr):
    c=item(parent,'owl:Class')
    coll=item(c,'owl:intersectionOf',attrs={t('rdf:parseType'):'Collection'})
    for q in expr:
        if isinstance(q,str): item(coll,'rdf:Description',about=iri+q)
        else: restriction(coll,*q)
def collection(parent,names):
    for n in names:item(parent,'rdf:Description',about=iri+n)
def make(data,path,version):
    R=E.Element(t('rdf:RDF'))
    onto=item(R,'owl:Ontology',about=base)
    item(onto,'owl:versionIRI',resource=base+'/'+version)
    item(onto,'rdfs:comment',content='CF321 project. Fictional catalog and records; no real academic information.')
    for cl,comment in [('Student','Fictional learner'),('Course','Catalog entry'),('CourseCandidate','One student and course pair requested for consideration'),('EligibleCandidate','A candidate supported by the modeled prerequisite rules')]:
        c=item(R,'owl:Class',about=iri+cl)
        item(c,'rdfs:comment',content=comment)
        if cl=='EligibleCandidate':item(c,'rdfs:subClassOf',resource=iri+'CourseCandidate')
    for name,kind,domain,rang,func in [('completedCourse','ObjectProperty','Student','Course',False),('requiresCourse','ObjectProperty','Course','Course',False),('hasStudent','ObjectProperty','CourseCandidate','Student',True),('forCourse','ObjectProperty','CourseCandidate','Course',True),('courseCode','DatatypeProperty','Course','http://www.w3.org/2001/XMLSchema#string',True),('courseTitle','DatatypeProperty','Course','http://www.w3.org/2001/XMLSchema#string',True)]:
        p=item(R,'owl:'+kind,about=iri+name)
        item(p,'rdfs:domain',resource=iri+domain)
        item(p,'rdfs:range',resource=rang if rang.startswith('http') else iri+rang)
        if func:item(p,'rdf:type',resource=ns['owl']+'FunctionalProperty')
    all_names=[]
    for course,code,title,reqs in data['catalog']:
        i=item(R,'owl:NamedIndividual',about=iri+course);all_names.append(course)
        item(i,'rdf:type',resource=iri+'Course')
        item(i,'a:courseCode',content=code,attrs={t('rdf:datatype'):'http://www.w3.org/2001/XMLSchema#string'})
        item(i,'a:courseTitle',content=title,attrs={t('rdf:datatype'):'http://www.w3.org/2001/XMLSchema#string'})
        for req in reqs:item(i,'a:requiresCourse',resource=iri+req)
        cl=item(R,'owl:Class',about=iri+'EligibleFor'+course)
        item(cl,'rdfs:subClassOf',resource=iri+'EligibleCandidate')
        terms=['CourseCandidate',('forCourse','hasValue',course)]
        if reqs:
            terms.append(('hasStudent','someValuesFrom',['Student',*[('completedCourse','hasValue',x) for x in reqs]]))
        intersect(item(cl,'owl:equivalentClass'),terms)
    for st,completions in data['students'].items():
        i=item(R,'owl:NamedIndividual',about=iri+st);all_names.append(st)
        item(i,'rdf:type',resource=iri+'Student')
        for c in completions:item(i,'a:completedCourse',resource=iri+c)
    for st,courses in data['candidates'].items():
        for c in courses:
            n=st+'_'+c;i=item(R,'owl:NamedIndividual',about=iri+n);all_names.append(n)
            item(i,'rdf:type',resource=iri+'CourseCandidate')
            item(i,'a:hasStudent',resource=iri+st)
            item(i,'a:forCourse',resource=iri+c)
    dis=item(R,'owl:AllDisjointClasses')
    collection(item(dis,'owl:members',attrs={t('rdf:parseType'):'Collection'}),['Student','Course','CourseCandidate'])
    diff=item(R,'owl:AllDifferent')
    collection(item(diff,'owl:distinctMembers',attrs={t('rdf:parseType'):'Collection'}),all_names)
    E.indent(R)
    E.ElementTree(R).write(path,encoding='utf-8',xml_declaration=True)

out=root/'ontology'
out.mkdir(exist_ok=True)
make(sample,out/'SmartAcademicAdvisor.owl','baseline')
after=copy.deepcopy(sample)
change=sample['demoChange']
after['students'][change['student']].append(change['completed'])
make(after,out/'SmartAcademicAdvisor_After.owl','demo-after')


import sys, xml.etree.ElementTree as ET
ns={'p':'http://pmd.sourceforge.net/report/2.0.0'}
t=ET.parse('target/pmd.xml'); n=0
for f in t.getroot().findall('p:file',ns):
    for v in f.findall('p:violation',ns):
        n+=1; print(f"{f.get('name').split('event')[-1]:<45} line {v.get('beginline'):>3}  {v.get('rule')}")
print(f"TOTAL PMD violations: {n}")

"""Segreti dell'autunno 2D: mucchio di foglie, foglie sciolte, masso crepato (pip install cairocffi pillow)."""
import cairocffi as C, math, random
from PIL import Image
import os
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../app/src/main/res/drawable-nodpi/')
PAL=[((.86,.27,.10),(.62,.14,.06)),((.95,.52,.10),(.75,.32,.05)),((.98,.76,.18),(.80,.52,.08)),((.72,.38,.14),(.46,.21,.07)),((.62,.66,.18),(.38,.44,.10))]
def maple(c):
    pts=[(0,-1),(.16,-.62),(.40,-.74),(.34,-.40),(.86,-.46),(.70,-.18),(.98,0),(.52,.22),(.58,.44),(.10,.36),(0,.5)]
    c.move_to(*pts[0])
    for p in pts[1:]: c.line_to(*p)
    for p in reversed(pts[1:-1]): c.line_to(-p[0],p[1])
    c.close_path()
def oak(c):
    c.move_to(0,-1); 
    for s in (1,-1):
        ys=[-.75,-.35,.05,.4] if s==1 else [.4,.05,-.35,-.75]
        for y in ys:
            if s==1: c.curve_to(.55*s,y-.22,.6*s,y+.12,.2*s,y+.2)
            else: c.curve_to(.6*s,y+.12,.55*s,y-.22,.2*s,y-.2)
        if s==1: c.line_to(0,.7)
    c.close_path()
def beech(c):
    c.move_to(0,-1); c.curve_to(.75,-.55,.65,.35,0,.75); c.curve_to(-.65,.35,-.75,-.55,0,-1); c.close_path()
SH=[maple,oak,beech]
def leaf(c,x,y,r,a,sh,col,dark=0.0,line=None):
    c.save(); c.translate(x,y); c.rotate(a); c.scale(r,r)
    SH[sh](c); A,B=PAL[col]; k=1-dark
    g=C.LinearGradient(-.7,-.8,.7,.8); g.add_color_stop_rgb(0,*[min(1,v*k*1.08) for v in A]); g.add_color_stop_rgb(1,*[v*k for v in B]); c.set_source(g); c.fill_preserve()
    c.set_source_rgb(.20*k,.09*k,.04*k); c.set_line_width((line or 2.4)/r); c.set_line_join(C.LINE_JOIN_ROUND); c.stroke()
    c.set_source_rgba(.25*k,.10*k,.04*k,.55); c.set_line_width(1.5/r)
    c.move_to(0,-.8); c.line_to(0,.9)
    for s in (1,-1):
        for t in (-.4,-.05): c.move_to(0,t+.18); c.line_to(.42*s,t-.12)
    c.stroke(); c.restore()
def save(s,n):
    w,h=s.get_width(),s.get_height(); im=Image.frombuffer('RGBa',(w,h),bytes(s.get_data()),'raw','BGRa',0,1).convert('RGBA'); im.save(OUT+n+'.png'); return im
random.seed(11)
W,H=448,216; s=C.ImageSurface(C.FORMAT_ARGB32,W,H); c=C.Context(s)
top=lambda x: H-14-(H-50)*max(0,1-abs((x-W/2)/(W/2-34))**2.1)**.9
L=[]
for i in range(900):
    x=random.uniform(30,W-30); t=top(x); y=random.uniform(t,H-22) if t<H-22 else H-22
    L.append((x,y,t))
L.sort(key=lambda q:(q[1]-q[2])*-1+random.uniform(-14,14))      # dietro quelle in fondo, sopra quelle in cima
# base scura
c.move_to(26,H-8)
for x in range(26,W-25,6): c.line_to(x,min(H-8,top(x)+10))
c.line_to(W-26,H-8); c.close_path(); c.set_source_rgb(.33,.14,.06); c.fill()
L=L[-330:] if False else random.sample(L,430)
L.sort(key=lambda q:-(q[1]-q[2])+random.uniform(-22,22))
for x,y,t in L:
    d=min(1,(y-t)/110); leaf(c,x,y,random.uniform(17,25),random.uniform(0,6.28),random.choice([0,0,1,2]),random.choices(range(5),[5,6,4,3,1.4])[0],.02+.27*d)
for x in (22,48,W-30,W-60,92,W-104): leaf(c,x,H-14-random.uniform(0,5),random.uniform(16,20),random.uniform(0,6.28),random.choice([0,1,2]),random.randrange(4),.1)
save(s,'fx_leaves')
for i,(sh,col) in enumerate([(0,0),(1,1),(2,2)]):
    s=C.ImageSurface(C.FORMAT_ARGB32,64,64); c=C.Context(s); leaf(c,32,33,26,0.15,sh,col,0,3); save(s,'fx_leaf_%d'%i)
# il masso crepato: quello dell'estate, con l'erba d'autunno e la crepa
def crack(x,y,a,l,w,d):
    P=[(x,y)]
    while l>0:
        st=random.uniform(12,22); a2=a+random.uniform(-.75,.75); x+=st*math.cos(a2); y+=st*math.sin(a2); P.append((min(284,max(4,x)),min(188,max(4,y)))); l-=st
        if d and random.random()<.38: crack(P[-1][0],P[-1][1],a+random.choice((-1,1))*random.uniform(.6,1.2),l*.55,w*.6,d-1)
    n=len(P)
    for dx,col in ((1.6,(.95,.92,.85,.35)),(0,(.08,.05,.04,.95))):
        for i in range(n-1):
            c.set_source_rgba(*col); c.set_line_width(max(1.4,w*(1-i/n))); c.move_to(P[i][0]+dx,P[i][1]+dx); c.line_to(P[i+1][0]+dx,P[i+1][1]+dx); c.stroke()
rock=Image.open(OUT+'o2_rock_b.png').convert('RGBA'); w,h=rock.size
import colorsys
px=rock.load()
for y in range(h):
    for x in range(w):
        r,g,b,a=px[x,y]
        if a and g>r*1.12 and g>b*1.2:
            hh,ss,v=colorsys.rgb_to_hsv(r/255,g/255,b/255); hh=.085+.05*((x*7+y*3)%11)/11; r,g,b=colorsys.hsv_to_rgb(hh,min(1,ss*1.0),min(1,v*1.15)); px[x,y]=(int(r*255),int(g*255),int(b*255),a)
s=C.ImageSurface(C.FORMAT_ARGB32,w,h); c=C.Context(s); c.set_line_cap(C.LINE_CAP_ROUND); random.seed(8)
for a,l in ((1.45,150),(.5,90),(2.6,95),(1.05,80),(-1.5,20)): crack(w/2+4,46,a,l,6,2)
cr=Image.frombuffer('RGBa',(w,h),bytes(s.get_data()),'raw','BGRa',0,1).convert('RGBA')
from PIL import ImageChops
cr.putalpha(ImageChops.multiply(cr.getchannel('A'),rock.getchannel('A')))
rock.alpha_composite(cr); rock.save(OUT+'fx_boulder.png')

# la bolla di carica dei livelli della batteria: una bolla d'aria con dentro il fulmine
s=C.ImageSurface(C.FORMAT_ARGB32,160,160); c=C.Context(s)
g=C.RadialGradient(80,80,20,80,80,78); g.add_color_stop_rgba(0,1,.95,.45,.75); g.add_color_stop_rgba(.55,1,.85,.25,.28); g.add_color_stop_rgba(1,1,.8,.2,0); c.set_source(g); c.arc(80,80,78,0,7); c.fill()
g=C.RadialGradient(66,60,6,80,80,54); g.add_color_stop_rgba(0,.92,1,1,.55); g.add_color_stop_rgba(.7,.45,.85,.95,.35); g.add_color_stop_rgba(1,.25,.65,.85,.75); c.set_source(g); c.arc(80,80,54,0,7); c.fill_preserve(); c.set_source_rgb(.06,.22,.32); c.set_line_width(4); c.stroke()
P=[(88,38),(56,86),(76,86),(68,122),(104,72),(83,72)]
c.move_to(*P[0]); [c.line_to(*p) for p in P[1:]]; c.close_path(); g=C.LinearGradient(0,38,0,122); g.add_color_stop_rgb(0,1,.97,.55); g.add_color_stop_rgb(1,1,.72,.08); c.set_source(g); c.fill_preserve(); c.set_line_join(C.LINE_JOIN_ROUND); c.set_source_rgb(.30,.15,.02); c.set_line_width(5); c.stroke()
c.save(); c.translate(60,54); c.rotate(-.7); c.scale(13,7); c.arc(0,0,1,0,7); c.restore(); c.set_source_rgba(1,1,1,.85); c.fill()
save(s,'fx_charge')

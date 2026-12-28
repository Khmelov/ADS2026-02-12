package by.bsuir.dsa.csv2026.gr510901.Тимошенко;

import java.io.*;
import java.util.*;
import org.junit.*;
import static java.lang.Math.max;
public class Solution {
  static int read(StringTokenizer s) { return Integer.parseInt(s.nextToken()); }
  static int root(long x) {
    int r=0;
    for(int bit=32768;bit>0;bit>>=1) {
      long v=r+bit;
      if(v*v<=x) r+=bit;
    }
    return r;
  }
  public static void main(String[] a) throws IOException {
    var in=new BufferedReader(new InputStreamReader(System.in));
    var out=new PrintWriter(System.out);
    var s=new StringTokenizer(in.readLine());
    int n=read(s), k=read(s), h=read(s), d=read(s);
    int[] ring=new int[3*k], f=new int[3];
    long[] sum=new long[3], hue=new long[3];
    long den=1;
    int cap=Math.min(h,65536), lo=0, end=0, sz=0;
    int[] pos=new int[cap], val=new int[cap];
    int b=0, at=0, left=0, lv=0, len=0;
    String prev="";
    for(int i=0;i<n;i++) {
      if(left==0) {
        s=new StringTokenizer(in.readLine());
        left=read(s);
        long e=0;
        f[0]=f[1]=f[2]=0;
        for(int j=1;j<=16;j++) {
          int x=read(s);
          e+=(long)x*x;
          if(j<=6) f[0]+=x;
          if(j>=6 && j<=11) f[1]+=x;
          if(j>=11) f[2]+=x;
        }
        lv=root(e/16);
      }
      left--;
      if(sz>0 && pos[lo]<=i-h) {
        if(++lo==cap) lo=0;
        sz--;
      }
      while(sz>0) {
        int j=end==0?cap-1:end-1;
        if(val[j]>lv) break;
        end=j;
        sz--;
      }
      pos[end]=i;
      val[end]=lv;
      if(++end==cap) end=0;
      sz++;
      b=max(val[lo],b-d);
      for(int c=0;c<3;c++) {
        sum[c]+=f[c]-ring[at];
        ring[at++]=f[c];
      }
      if(at==ring.length) at=0;
      long m=max(sum[0],max(sum[1],sum[2]));
      if(m>0) {
        den=m;
        System.arraycopy(sum,0,hue,0,3);
      }
      String rgb=b*hue[0]/den+" "+b*hue[1]/den+" "+b*hue[2]/den;
      if(!rgb.equals(prev)) {
        if(len>0) out.write(len+" "+prev+"\n");
        prev=rgb;
        len=0;
      }
      len++;
    }
    out.write(len+" "+prev+"\n");
    out.flush();
  }
  void test(String src,String exp) {
    var in=System.in;
    var out=System.out;
    var buf=new ByteArrayOutputStream();
    try {
      System.setIn(new ByteArrayInputStream(src.getBytes()));
      System.setOut(new PrintStream(buf));
      main(new String[0]);
    } catch(IOException ex) {
      throw new UncheckedIOException(ex);
    } finally {
      System.setIn(in);
      System.setOut(out);
    }
    Assert.assertEquals(exp,buf.toString().trim());
  }
  String row(int n,int x) {
    return n+(" "+x).repeat(16)+"\n";
  }
  final String red="1 240 240 240 240 0 0 0 0 0 0 0 0 0 0 0 0\n";
  final String blue="1 0 0 0 0 0 0 0 0 0 0 0 240 240 240 240 0\n";
  @Test public void example() {
    test("6 2 2 30\n"+red+blue+row(4,0),
      "1 120 0 0\n1 120 0 120\n1 0 0 120\n1 0 0 90\n1 0 0 60\n1 0 0 30");
  }
  @Test public void silence() {
    test("1 1 1 1\n"+row(1,0),"1 0 0 0");
  }
  @Test public void square() {
    test("3 1 1 65535\n"+row(1,65535)+row(1,1)+row(1,0),
      "1 65535 65535 65535\n1 1 1 1\n1 0 0 0");
  }
  @Test public void shared() {
    test("2 1 1 65535\n1 0 0 0 0 0 120 0 0 0 0 0 0 0 0 0 0\n"+
      "1 0 0 0 0 0 0 0 0 0 0 240 0 0 0 0 0","1 30 30 0\n1 0 60 60");
  }
  @Test public void fade() {
    test("12 3 2 50\n"+row(1,0)+red+blue+"1 0 0 0 0 0 0 80 80 80 80 0 0 0 0 0 0\n"+
      row(4,0)+red+row(3,0),"1 0 0 0\n1 120 0 0\n1 120 0 120\n1 120 40 120\n"+
      "1 0 23 70\n1 0 20 0\n2 0 0 0\n2 120 0 0\n1 70 0 0\n1 20 0 0");
  }
  @Test public void ratio() {
    test("2 1 2 1\n"+row(1,49)+"1 49 0 0 0 0 0 1 0 0 0 0 0 0 0 0 0",
      "1 49 49 49\n1 49 1 0");
  }
  @Test public void floor() {
    test("1 1 1 1\n1"+" 100".repeat(15)+" 99","1 99 99 98");
  }
  @Test public void weak() {
    test("4 1 3 30\n"+red+"1"+" 0".repeat(15)+" 3\n"+row(2,0),
      "1 120 0 0\n2 0 0 120\n1 0 0 90");
  }
  final String high=" 0".repeat(11)+" 60000".repeat(4)+" 0";
  @Test public void sums() {
    test("12004 12000 1 65535\n"+row(12000,65535)+4+high,
      "12000 65535 65535 65535\n1 29998 29998 30000\n1 29996 29996 30000\n"+
      "1 29995 29995 30000\n1 29993 29993 30000");
  }
  @Test public void stress() {
    String s="200000 120001 70001 1000\n";
    for(int i=0;i<32;i++) {
      int t=i&15, x=64000-2000*t-(t>=3?8000:0);
      s+=(i==31?6245:6250)+(" "+x).repeat(2)+" 0 0 0 "+x+
        " 0 0 0 0 "+x+" 0 0 0 0 0\n";
    }
    String p="76250 32000 21333 10666\n6250 31000 20666 10333\n6250 30000 20000 10000\n"+
      "1 29000 19333 9666\n1 28000 18666 9333\n1 27000 18000 9000\n"+
      "1 26000 17333 8666\n6246 25000 16666 8333\n";
    test(s+5+high,p+"5000 24000 16000 8000\n"+p+
      "4995 24000 16000 8000\n2 30000 20000 10000\n2 30000 20000 10001\n1 30000 20000 10002");
  }
}
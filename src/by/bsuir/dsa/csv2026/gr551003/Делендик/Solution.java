package by.bsuir.dsa.csv2026.gr551003.Делендик;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class Solution {
    static int n;
    static int[] tin,tout,head,to,next,lazy;
    static long[] tree;
    static boolean[] marked;
    static int ec;

    static void dfs() {
        tin=new int[n+1]; tout=new int[n+1];
        int[] st=new int[n], it=head.clone();
        int top=0,t=0;
        st[top++]=1; tin[1]=t++;
        while(top>0) {
            int v=st[top-1],e=it[v];
            if(e==-1) { tout[v]=t-1; top--; }
            else {
                it[v]=next[e];
                int u=to[e];
                tin[u]=t++; st[top++]=u;
            }
        }
    }

    static void add(int u,int v) {
        to[ec]=v; next[ec]=head[u]; head[u]=ec++;
    }

    static void apply(int v,int l,int r,int x) {
        tree[v]=(long)(r-l+1)*x; lazy[v]=x; marked[v]=true;
    }

    static void push(int v,int l,int r) {
        if(!marked[v]||l==r)return;
        int m=(l+r)/2;
        apply(v*2,l,m,lazy[v]);
        apply(v*2+1,m+1,r,lazy[v]);
        marked[v]=false;
    }

    static void build(int v,int l,int r,int[] a) {
        if(l==r) { tree[v]=a[l]; return; }
        int m=(l+r)/2;
        build(v*2,l,m,a); build(v*2+1,m+1,r,a);
        tree[v]=tree[v*2]+tree[v*2+1];
    }

    static void update(int v,int l,int r,int ql,int qr,int x) {
        if(ql<=l&&r<=qr) { apply(v,l,r,x); return; }
        push(v,l,r);
        int m=(l+r)/2;
        if(ql<=m)update(v*2,l,m,ql,qr,x);
        if(qr>m)update(v*2+1,m+1,r,ql,qr,x);
        tree[v]=tree[v*2]+tree[v*2+1];
    }

    static long query(int v,int l,int r,int ql,int qr) {
        if(ql<=l&&r<=qr)return tree[v];
        push(v,l,r);
        int m=(l+r)/2;
        long s=0;
        if(ql<=m)s+=query(v*2,l,m,ql,qr);
        if(qr>m)s+=query(v*2+1,m+1,r,ql,qr);
        return s;
    }

    public static void main(String[] args) throws Exception {
        Scanner sc=new Scanner(System.in);
        n=sc.nextInt(); int q=sc.nextInt();
        int[] a=new int[n+1];
        for(int i=1;i<=n;i++)a[i]=sc.nextInt();
        head=new int[n+1]; Arrays.fill(head,-1);
        to=new int[n-1]; next=new int[n-1];
        for(int i=0;i<n-1;i++)add(sc.nextInt(),sc.nextInt());
        dfs();
        int[] b=new int[n];
        for(int i=1;i<=n;i++)b[tin[i]]=a[i];
        tree=new long[4*n]; lazy=new int[4*n];
        marked=new boolean[4*n];
        build(1,0,n-1,b);
        StringBuilder out=new StringBuilder();
        while(q-->0) {
            int type=sc.nextInt(),v=sc.nextInt();
            if(type==1)update(1,0,n-1,tin[v],tout[v],sc.nextInt());
            else out.append(query(1,0,n-1,tin[v],tout[v])).append('\n');
        }
        System.out.print(out);
    }

    public static class MainTest {
        String run(String input) throws Exception {
            InputStream oldIn=System.in;
            PrintStream oldOut=System.out;
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try {
                System.setIn(new ByteArrayInputStream(input.getBytes()));
                System.setOut(new PrintStream(out));
                Solution.main(new String[0]);
            } finally {
                System.setIn(oldIn); System.setOut(oldOut);
            }
            return out.toString().trim().replace("\r\n","\n");
        }

        void check(String in,String expected) throws Exception {
            assertEquals(expected,run(in));
        }

        @Test(timeout = 5000)
        public void testAll() throws Exception {
            check("5 5\n10 20 30 40 50\n1 2\n1 3\n2 4\n2 5\n2 1\n2 2\n1 2 7\n2 1\n2 2",
                    "150\n110\n61\n21");
            check("4 4\n5 10 15 20\n1 2\n1 3\n3 4\n2 3\n1 3 8\n2 1\n2 3",
                    "35\n31\n16");
            check("6 7\n12 5 8 20 15 30\n1 2\n1 3\n2 4\n2 5\n3 6\n2 4\n2 2\n1 2 0\n2 1\n2 2\n1 3 10\n2 1",
                    "20\n40\n50\n0\n32");
            check("7 8\n10 20 30 40 50 60 70\n1 2\n1 3\n2 4\n2 5\n3 6\n6 7\n2 1\n1 1 5\n2 1\n1 2 9\n2 1\n2 2\n1 6 0\n2 3",
                    "280\n35\n47\n27\n5");
            check("8 9\n3 6 9 12 15 18 21 24\n1 2\n1 3\n2 4\n2 5\n3 6\n3 7\n7 8\n2 1\n2 3\n1 3 4\n2 1\n1 7 0\n2 3\n1 1 2\n2 1\n2 8",
                    "108\n72\n52\n8\n16\n2");
            check("5 7\n0 255 100 50 25\n1 2\n1 3\n2 4\n2 5\n2 1\n2 2\n1 2 10\n2 1\n2 2\n1 4 255\n2 2",
                    "430\n330\n130\n30\n275");
            check("6 8\n255 0 100 50 25 10\n1 2\n1 3\n2 4\n2 5\n3 6\n2 2\n1 2 255\n2 1\n2 2\n1 1 0\n2 3\n1 6 100\n2 1",
                    "75\n1130\n765\n0\n100");
            check("7 8\n1 2 3 4 5 6 7\n1 2\n1 3\n2 4\n2 5\n3 6\n6 7\n2 1\n2 2\n1 6 255\n2 3\n1 2 0\n2 1\n1 1 10\n2 7",
                    "28\n11\n513\n514\n10");
            check("9 9\n15 30 45 60 75 90 105 120 135\n1 2\n1 3\n2 4\n2 5\n3 6\n3 7\n6 8\n6 9\n2 1\n2 3\n1 8 255\n2 6\n1 3 0\n2 1\n1 2 128\n2 2\n2 9",
                    "675\n495\n480\n180\n384\n0");
        }
    }
}

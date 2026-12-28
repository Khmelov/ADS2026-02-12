package by.bsuir.dsa.csv2026.gr510902.Вишневская;

import java.io.*;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static class Node {
        int len, pre, suf, best;
        Node(int len, int free) { this.len = len; pre = suf = best = free; }
    }
    static class Tree {
        Node[] t;
        int[] lazy;
        Tree(int n) { t = new Node[4*n+4]; lazy = new int[t.length]; Arrays.fill(lazy,-1); build(1,1,n); }
        void build(int v,int l,int r) {
            t[v]=new Node(r-l+1,r-l+1);
            if(l<r){int m=(l+r)/2; build(v*2,l,m); build(v*2+1,m+1,r);}
        }
        Node merge(Node a,Node b){
            Node c=new Node(a.len+b.len,0);
            c.pre=a.pre==a.len?a.len+b.pre:a.pre;
            c.suf=b.suf==b.len?b.len+a.suf:b.suf;
            c.best=Math.max(Math.max(a.best,b.best),a.suf+b.pre);
            return c;
        }
        void apply(int v,int tag){lazy[v]=tag; Node a=t[v]; a.pre=a.suf=a.best=tag==0?a.len:0;}
        void push(int v){if(lazy[v]!=-1 && t[v].len>1){apply(v*2,lazy[v]);apply(v*2+1,lazy[v]);lazy[v]=-1;}}
        void assign(int v,int l,int r,int a,int b,int tag){
            if(b<l||r<a)return;
            if(a<=l&&r<=b){apply(v,tag);return;}
            push(v);int m=(l+r)/2;
            assign(v*2,l,m,a,b,tag);assign(v*2+1,m+1,r,a,b,tag);
            t[v]=merge(t[v*2],t[v*2+1]);
        }
        int first(int v,int l,int r,int k){
            if(l==r)return l;
            push(v);int m=(l+r)/2;
            if(t[v*2].best>=k)return first(v*2,l,m,k);
            if(t[v*2].suf+t[v*2+1].pre>=k)return m-t[v*2].suf+1;
            return first(v*2+1,m+1,r,k);
        }
        Node query(int v,int l,int r,int a,int b){
            if(a<=l&&r<=b)return t[v];
            push(v);int m=(l+r)/2;
            if(b<=m)return query(v*2,l,m,a,b);
            if(a>m)return query(v*2+1,m+1,r,a,b);
            return merge(query(v*2,l,m,a,b),query(v*2+1,m+1,r,a,b));
        }
    }
    static int next(InputStream in) throws IOException {
        int c; do {c=in.read(); if(c==-1)return -1;} while(c<=32);
        int x=0; while(c>32){x=x*10+c-'0';c=in.read();} return x;
    }
    public static void main(String[] args) throws Exception {
        InputStream in=new BufferedInputStream(System.in);
        int n=next(in),q=next(in); if(n<1)return;
        Tree t=new Tree(n); StringBuilder out=new StringBuilder();
        while(q-->0){int type=next(in),a=next(in);
            if(type==1){int s=-1;if(t.t[1].best>=a){s=t.first(1,1,n,a);t.assign(1,1,n,s,s+a-1,1);}out.append(s).append('\n');}
            else {int b=next(in);if(type==2)t.assign(1,1,n,a,a+b-1,0);else out.append(t.query(1,1,n,a,b).best).append('\n');}
        }
        System.out.print(out);
    }
    private String run(String input) throws Exception {
        InputStream oldIn=System.in; PrintStream oldOut=System.out;
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        try {System.setIn(new ByteArrayInputStream(input.getBytes()));System.setOut(new PrintStream(out));main(new String[0]);}
        finally {System.setIn(oldIn);System.setOut(oldOut);}
        return out.toString().trim().replace("\r\n","\n");
    }
    @Test public void test1() throws Exception {
        assertEquals("1\n4\n-1\n3\n1\n3\n0", run("10 8\n1 3\n1 4\n1 5\n2 1 3\n3 1 10\n1 3\n3 1 10\n3 1 7"));
    }
    @Test public void test2() throws Exception {
        assertEquals("1\n3\n5\n7\n-1\n2\n3", run("8 9\n1 2\n1 2\n1 2\n1 2\n2 3 2\n2 7 2\n1 3\n3 1 8\n1 2"));
    }
    @Test public void test3() throws Exception {
        assertEquals("1\n-1\n1\n1", run("1 6\n1 1\n1 1\n2 1 1\n3 1 1\n2 1 1\n1 1"));
    }
    @Test public void test4() throws Exception {
        assertEquals("1", run("1 1\n3 1 1"));
    }
    @Test public void test5() throws Exception {
        assertEquals("1\n200000\n-1\n0\n200000\n1\n1", run("200000 9\n1 199999\n1 1\n1 1\n3 1 200000\n2 1 200000\n3 1 200000\n1 200000\n2 200000 1\n3 199999 200000"));
    }
    @Test public void test6() throws Exception {
        assertEquals("1\n17\n2\n12\n14\n3\n24\n10\n15\n22\n5", run("40 20\n2 3 4\n1 1\n3 1 18\n2 3 14\n2 7 3\n1 1\n3 24 35\n2 35 6\n3 1 16\n1 8\n2 32 4\n2 10 3\n3 17 40\n2 18 4\n1 12\n2 5 1\n2 15 4\n1 2\n1 4\n1 1"));
    }
    @Test public void test7() throws Exception {
        assertEquals("1\n2\n3\n4\n5\n6\n7\n8\n9\n10\n11\n12\n13\n14\n15\n16\n17\n18\n19\n20", run("1000 20\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1\n1 1"));
    }
    @Test public void test8() throws Exception {
        assertEquals("143857\n48280\n22058\n41349\n1\n26664\n76222\n14\n63880\n17\n19\n20924\n29\n31", run("200000 20\n3 35815 179671\n3 82978 131257\n2 166545 3\n3 89749 111806\n3 138632 179980\n2 186015 3\n1 13\n3 161568 188231\n3 15919 92140\n1 3\n3 89388 153267\n1 2\n2 150247 7\n2 76855 5\n2 132628 2\n1 10\n3 230 21153\n1 2\n2 92809 6\n1 3"));
    }
    @Test public void test9() throws Exception {
        assertEquals("1\n86447\n170403\n2288\n2458\n28870\n5234\n8626\n10991\n11426\n13653\n52773\n15465\n16246\n4998\n18601", run("200000 20\n2 98371 29906\n1 2287\n2 10502 619\n3 17559 104005\n2 73627 1993\n3 15462 185864\n1 170\n2 94175 787\n1 2776\n3 5724 34593\n1 3392\n1 2365\n1 435\n1 2227\n1 1812\n3 72802 125574\n1 781\n1 2355\n3 82330 87327\n1 1584"));
    }
    @Test public void test10() throws Exception {
        assertEquals("1\n24\n176183\n76\n185891\n191599\n183076\n230\n232\n195803\n186088\n179690\n241\n165044\n267\n171257", run("200000 20\n1 23\n1 52\n3 7511 183693\n1 154\n3 13838 199728\n3 8338 199936\n3 6743 189818\n1 2\n1 9\n2 110816 180\n3 2530 198332\n3 100 186328\n2 88109 189\n3 19724 199413\n1 26\n3 18990 184033\n2 140525 62\n1 13\n2 184115 12\n3 11970 183226"));
    }
}

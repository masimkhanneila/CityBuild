package citybuild.algorithms;

public class UnionFind {
    private int[] parent;
    private int[] size;
    private int count;
    public UnionFind(int n) {
        count = n;
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }
    public int find(int p) {
        while(parent[p] != p) {
            parent[p] = parent[parent[p]];
            p = parent[p];
        }
        return p;
    }
    public void union(int p, int q) {
        int rootP = find(p);
        int rootQ = find(q);
        if (rootP == rootQ) {
            return;
        }
        if (size[rootP] > size[rootQ]) {
            parent[rootQ] = rootP;
            size[rootP] += size[rootQ];
        }
        else if (size[rootP] < size[rootQ]) {
            parent[rootP] = rootQ;
            size[rootQ] += size[rootP];
        }
        else {
            parent[rootQ] = rootP;
            size[rootP] += size[rootQ];
        }
        count--;
    }
    public boolean isConnected(int p, int q) {
        return find(p) == find(q);
    }
    public int count() {
        return count;
    }
    public int size(int p) {
        return size[find(p)];
    }
    public static void main(String[] args) {
        UnionFind uf = new UnionFind(5);
        uf.union(0,1);
        uf.union(1,2);
        uf.union(3,4);
        System.out.println(uf.isConnected(0,2));
        System.out.println(uf.isConnected(0,4));
        System.out.println(uf.size(1));
        uf.union(0,2);
        uf.union(2,4);
        System.out.println(uf.size(4));
    }
}

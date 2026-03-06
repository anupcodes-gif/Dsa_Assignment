class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;

    TreeNode(int val) {
        this.val = val;
    }

    TreeNode(int val, TreeNode left, TreeNode right) {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

public class HydropowerPlant {
    private int maxGeneration;

    public int maxPathSum(TreeNode root) {
        maxGeneration = Integer.MIN_VALUE;
        calculateMaxPathDown(root);
        return maxGeneration;
    }

    private int calculateMaxPathDown(TreeNode node) {
        if (node == null) {
            return 0;
        }

        int leftMax = Math.max(0, calculateMaxPathDown(node.left));
        int rightMax = Math.max(0, calculateMaxPathDown(node.right));

        maxGeneration = Math.max(maxGeneration, leftMax + rightMax + node.val);

        return Math.max(leftMax, rightMax) + node.val;
    }

    public static void main(String[] args) {
        HydropowerPlant plant = new HydropowerPlant();

        TreeNode root1 = new TreeNode(1, new TreeNode(2), new TreeNode(3));
        System.out.println(plant.maxPathSum(root1)); 

        TreeNode root2 = new TreeNode(-10);
        root2.left = new TreeNode(9);
        root2.right = new TreeNode(20);
        root2.right.left = new TreeNode(15);
        root2.right.right = new TreeNode(7);
        System.out.println(plant.maxPathSum(root2)); 
    }
}

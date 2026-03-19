package org.example.paths;

import com.networknt.schema.JsonNodePath;
import com.networknt.schema.PathType;

/**
 * Demonstrates JsonNodePath usage in json-schema-validator 1.5.x.
 *
 * In 2.x:
 * - JsonNodePath -> NodePath
 *
 * JsonNodePath represents a path to a JSON node, used for instance locations
 * and evaluation paths in validation messages.
 */
public class JsonNodePathExample {

    /**
     * Create JsonNodePath instances and inspect their properties.
     * Uses: JsonNodePath, PathType
     */
    public void demonstrateJsonNodePath() {
        System.out.println("=== JsonNodePath Demo ===");

        // Create a path using JSON Pointer type
        JsonNodePath rootPointer = new JsonNodePath(PathType.JSON_POINTER);
        System.out.println("Root (JSON Pointer): '" + rootPointer + "'");

        // Append path elements
        JsonNodePath propertiesPath = rootPointer.append("properties");
        System.out.println("Appended 'properties': '" + propertiesPath + "'");

        JsonNodePath namePath = propertiesPath.append("name");
        System.out.println("Appended 'name': '" + namePath + "'");

        // Append numeric index
        JsonNodePath arrayPath = rootPointer.append("items").append(0);
        System.out.println("Array path: '" + arrayPath + "'");

        JsonNodePath deepArrayPath = rootPointer.append("items").append(2).append("value");
        System.out.println("Deep array path: '" + deepArrayPath + "'");
    }

    /**
     * Demonstrates path operations: getNameCount, getElement, getParent.
     * Uses: JsonNodePath.getNameCount(), getElement(int), getParent()
     */
    public void demonstratePathOperations() {
        System.out.println("\n=== Path Operations ===");

        JsonNodePath root = new JsonNodePath(PathType.JSON_POINTER);
        JsonNodePath path = root.append("data").append("users").append(0).append("email");

        System.out.println("Full path: '" + path + "'");
        System.out.println("Name count: " + path.getNameCount());

        // Get elements
        for (int i = 0; i < path.getNameCount(); i++) {
            System.out.println("  Element[" + i + "]: " + path.getElement(i));
        }

        // Get parent
        JsonNodePath parent = path.getParent();
        System.out.println("Parent: '" + parent + "'");
        if (parent != null) {
            JsonNodePath grandParent = parent.getParent();
            System.out.println("Grandparent: '" + grandParent + "'");
        }
    }

    /**
     * Demonstrates different PathTypes: JSON_POINTER vs JSON_PATH.
     * Uses: PathType.JSON_POINTER, PathType.JSON_PATH
     */
    public void demonstratePathTypes() {
        System.out.println("\n=== Path Types ===");

        // JSON Pointer style: /properties/name
        JsonNodePath pointerPath = new JsonNodePath(PathType.JSON_POINTER);
        pointerPath = pointerPath.append("data").append("users").append(0).append("name");
        System.out.println("JSON Pointer: '" + pointerPath + "'");

        // JSON Path style: $.data.users[0].name
        JsonNodePath jsonPath = new JsonNodePath(PathType.JSON_PATH);
        jsonPath = jsonPath.append("data").append("users").append(0).append("name");
        System.out.println("JSON Path: '" + jsonPath + "'");

        // Legacy style
        JsonNodePath legacyPath = new JsonNodePath(PathType.LEGACY);
        legacyPath = legacyPath.append("data").append("users").append(0).append("name");
        System.out.println("Legacy: '" + legacyPath + "'");
    }

    /**
     * Demonstrates comparing and checking paths.
     */
    public void demonstratePathComparisons() {
        System.out.println("\n=== Path Comparisons ===");

        JsonNodePath path1 = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b");
        JsonNodePath path2 = new JsonNodePath(PathType.JSON_POINTER).append("a").append("b");
        JsonNodePath path3 = new JsonNodePath(PathType.JSON_POINTER).append("a").append("c");

        System.out.println("path1: '" + path1 + "'");
        System.out.println("path2: '" + path2 + "'");
        System.out.println("path3: '" + path3 + "'");
        System.out.println("path1.equals(path2): " + path1.equals(path2));
        System.out.println("path1.equals(path3): " + path1.equals(path3));

        // startsWith
        JsonNodePath prefix = new JsonNodePath(PathType.JSON_POINTER).append("a");
        System.out.println("path1 startsWith /a: " + path1.startsWith(prefix));
    }

    public static void main(String[] args) {
        JsonNodePathExample example = new JsonNodePathExample();
        example.demonstrateJsonNodePath();
        example.demonstratePathOperations();
        example.demonstratePathTypes();
        example.demonstratePathComparisons();
    }
}

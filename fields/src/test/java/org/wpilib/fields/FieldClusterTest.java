// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package org.wpilib.fields;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.avaje.jsonb.Jsonb;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;

class FieldClusterTest {
  private static final Pose3d CLUSTER_POSE = new Pose3d(1, 2, 0, new Rotation3d(0, 0, Math.PI / 2));
  private static final Transform3d OFFSET = new Transform3d(0, 0.5, 0, Rotation3d.ZERO);

  private static Field makeField() {
    return new Field(
        "Cluster Test Field",
        "2027",
        "Test",
        null,
        16.0,
        8.0,
        "frc",
        List.of(
            new FieldTag(1, Pose3d.ZERO),
            new FieldCluster(
                CLUSTER_POSE,
                List.of(
                    new FieldClusterTag(2, Transform3d.ZERO), new FieldClusterTag(3, OFFSET)))));
  }

  @Test
  void roundTripPreservesKinds() {
    var field = makeField();
    var type = Jsonb.instance().type(Field.class);

    var deserialized = type.fromJson(type.toJson(field));

    assertEquals(field, deserialized);
    assertInstanceOf(FieldTag.class, deserialized.getDetectables().get(0));
    assertInstanceOf(FieldCluster.class, deserialized.getDetectables().get(1));
  }

  @Test
  void legacyTagOnlyJsonStillLoads() {
    String json =
        """
        {"name":"Legacy","season":"2027","game":"Test","program":"frc",
         "field-dimensions":{"length":16.0,"width":8.0},
         "field-tags":[{"ID":7,"pose":{"translation":{"x":1.0,"y":0.0,"z":0.0},
           "rotation":{"quaternion":{"W":1.0,"X":0.0,"Y":0.0,"Z":0.0}}}}]}
        """;

    var field = Jsonb.instance().type(Field.class).fromJson(json);

    assertInstanceOf(FieldTag.class, field.getDetectables().get(0));
    assertEquals(new Pose3d(1, 0, 0, Rotation3d.ZERO), field.getTagPose(7).orElseThrow());
  }

  @Test
  void clusterJsonUsesTransforms() {
    String json =
        """
        {"name":"Cluster","season":"2027","game":"Test","program":"frc",
         "field-dimensions":{"length":16.0,"width":8.0},
         "field-tags":[{"pose":{"translation":{"x":1.0,"y":0.0,"z":0.0},
           "rotation":{"quaternion":{"W":1.0,"X":0.0,"Y":0.0,"Z":0.0}}},
          "tags":[{"ID":4,"transform":{"translation":{"x":0.0,"y":0.5,"z":0.0},
           "rotation":{"quaternion":{"W":1.0,"X":0.0,"Y":0.0,"Z":0.0}}}}]}]}
        """;

    var field = Jsonb.instance().type(Field.class).fromJson(json);

    var cluster = assertInstanceOf(FieldCluster.class, field.getDetectables().get(0));
    assertEquals(Map.of(4, new Transform3d(0, 0.5, 0, Rotation3d.ZERO)), cluster.getTagOffsets());
    assertEquals(new Pose3d(1, 0.5, 0, Rotation3d.ZERO), field.getTagPose(4).orElseThrow());
  }

  @Test
  void clusterTagPosesComposeWithClusterPose() {
    var field = makeField();
    assertEquals(CLUSTER_POSE.plus(OFFSET), field.getTagPose(3).orElseThrow());
    assertEquals(CLUSTER_POSE, field.getTagPose(2).orElseThrow());
    assertEquals(List.of(1, 2, 3), field.getTags().stream().map(FieldTag::getID).toList());
  }

  @Test
  void detectableTagPosesRespectOrigin() {
    var field = makeField();
    var origin = new Pose3d(-8, -4, 0, Rotation3d.ZERO);
    field.setOrigin(origin);

    Map<Integer, Pose3d> poses = field.getDetectableTagPoses(2).orElseThrow();

    assertEquals(2, poses.size());
    assertEquals(CLUSTER_POSE.relativeTo(origin), poses.get(2));
    assertEquals(Map.of(1, Pose3d.ZERO.relativeTo(origin)), field.getDetectableTagPoses(1).get());
    assertTrue(field.getDetectableTagPoses(99).isEmpty());
  }
}

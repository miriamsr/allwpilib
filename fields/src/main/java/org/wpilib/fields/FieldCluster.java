// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package org.wpilib.fields;

import io.avaje.jsonb.Json;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Transform3d;

/**
 * A rigid group of tags whose poses are known relative to a shared cluster pose.
 *
 * <p>Each tag's field pose is the cluster pose composed with that tag's offset.
 */
@Json
public final class FieldCluster implements FieldDetectable {
  @Json.Property("pose")
  private final Pose3d m_pose;

  @Json.Property("tags")
  private final List<FieldClusterTag> m_tags;

  /**
   * Constructs a field cluster.
   *
   * @param pose The cluster's pose in field coordinates.
   * @param tags The tags in this cluster, with poses relative to the cluster pose.
   */
  @Json.Creator
  public FieldCluster(Pose3d pose, List<FieldClusterTag> tags) {
    m_pose = Objects.requireNonNull(pose, "pose");
    m_tags = List.copyOf(Objects.requireNonNull(tags, "tags"));
  }

  @Override
  public Pose3d getPose() {
    return m_pose;
  }

  /**
   * Returns the tags in this cluster, with poses relative to the cluster pose.
   *
   * @return The tags in this cluster.
   */
  public List<FieldClusterTag> getTags() {
    return m_tags;
  }

  @Override
  public boolean containsTag(int id) {
    for (FieldClusterTag tag : m_tags) {
      if (tag.getID() == id) {
        return true;
      }
    }
    return false;
  }

  @Override
  public Map<Integer, Pose3d> getTagPoses() {
    Map<Integer, Pose3d> poses = new LinkedHashMap<>();
    for (FieldClusterTag tag : m_tags) {
      poses.put(tag.getID(), m_pose.plus(tag.getTransform()));
    }
    return poses;
  }

  /**
   * Returns each tag's offset from the cluster pose, keyed by tag ID.
   *
   * @return Each tag's offset from the cluster pose.
   */
  public Map<Integer, Transform3d> getTagOffsets() {
    Map<Integer, Transform3d> offsets = new LinkedHashMap<>();
    for (FieldClusterTag tag : m_tags) {
      offsets.put(tag.getID(), tag.getTransform());
    }
    return offsets;
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof FieldCluster other
        && m_pose.equals(other.m_pose)
        && m_tags.equals(other.m_tags);
  }

  @Override
  public int hashCode() {
    return Objects.hash(m_pose, m_tags);
  }

  @Override
  public String toString() {
    return "FieldCluster(pose: " + m_pose + ", tags: " + m_tags + ")";
  }
}

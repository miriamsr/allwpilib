// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package org.wpilib.fields;

import io.avaje.jsonb.Json;
import java.util.Objects;
import org.wpilib.math.geometry.Transform3d;

/** A tag within a {@link FieldCluster}, located by its transform from the cluster pose. */
@Json
public final class FieldClusterTag {
  @Json.Property("ID")
  private final int m_id;

  @Json.Property("transform")
  private final Transform3d m_transform;

  /**
   * Constructs a cluster tag.
   *
   * @param ID The tag's ID.
   * @param transform The transform from the cluster pose to this tag.
   */
  @SuppressWarnings("ParameterName")
  @Json.Creator
  public FieldClusterTag(int ID, Transform3d transform) {
    m_id = ID;
    m_transform = Objects.requireNonNull(transform, "transform");
  }

  /**
   * Returns the tag's ID.
   *
   * @return The tag's ID.
   */
  public int getID() {
    return m_id;
  }

  /**
   * Returns the transform from the cluster pose to this tag.
   *
   * @return The transform from the cluster pose to this tag.
   */
  public Transform3d getTransform() {
    return m_transform;
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof FieldClusterTag tag
        && m_id == tag.m_id
        && m_transform.equals(tag.m_transform);
  }

  @Override
  public int hashCode() {
    return Objects.hash(m_id, m_transform);
  }

  @Override
  public String toString() {
    return "FieldClusterTag(ID: " + m_id + ", transform: " + m_transform + ")";
  }
}

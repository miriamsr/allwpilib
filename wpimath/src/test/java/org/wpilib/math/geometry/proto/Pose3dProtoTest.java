// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package org.wpilib.math.geometry.proto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Quaternion;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Translation3d;
import org.wpilib.math.geometry.proto.detail.ProtobufPose3d;
import org.wpilib.util.protobuf.ProtobufBuffer;

class Pose3dProtoTest {
  private static final Pose3d DATA =
      new Pose3d(
          new Translation3d(1.1, 2.2, 1.1),
          new Rotation3d(new Quaternion(1.91, 0.3504, 3.3, 1.74)));

  @Test
  void testRoundtrip() {
    ProtobufPose3d proto = Pose3d.proto.createMessage();
    Pose3d.proto.pack(proto, DATA);

    Pose3d data = Pose3d.proto.unpack(proto);
    assertEquals(DATA.getTranslation(), data.getTranslation());
    assertEquals(DATA.getRotation(), data.getRotation());
  }

  @Test
  void testReusedBufferDoesNotKeepPreviousValues() throws IOException {
    // Java writes zeros explicitly, but other encoders, including the C++ one, leave them out
    ProtobufPose3d zero = Pose3d.proto.createMessage();
    zero.getMutableTranslation();
    zero.getMutableRotation().getMutableQ().setW(1);

    var buffer = ProtobufBuffer.create(Pose3d.proto);
    ProtobufPose3d nonzero = Pose3d.proto.createMessage();
    Pose3d.proto.pack(nonzero, DATA);
    buffer.read(nonzero.toByteArray());
    assertEquals(Pose3d.ZERO, buffer.read(zero.toByteArray()));

    buffer.write(DATA);
    assertEquals(Pose3d.ZERO, buffer.read(zero.toByteArray()));
  }
}

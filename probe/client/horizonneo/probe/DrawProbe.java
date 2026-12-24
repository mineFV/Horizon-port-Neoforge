package horizonneo.probe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.EnumSet;
import java.util.NoSuchElementException;
import java.util.Random;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** What a mod's renderers draw with: poses moved, turned and scaled, whose numbers are asked to the bit, and the corners and normals drawn under them. */
final class DrawProbe {
    private DrawProbe() {}

    static final Axis[] AXES = {Axis.XN, Axis.XP, Axis.YN, Axis.YP, Axis.ZN, Axis.ZP, Axis.of(new Vector3f(1, 2, -3)), Axis.of(new Vector3f(0, 0.7F, 0.7F))};

    /** A float's bits; the two zeros and what isn't a number one each: the sum of their products doesn't tell them apart. */
    static String bits(float f) {
        return Integer.toHexString(f == 0 ? 0 : Float.floatToIntBits(f));
    }

    static String of(Matrix4f m) {
        StringBuilder b = new StringBuilder();
        for (float f : new float[] {m.m00(), m.m01(), m.m02(), m.m03(), m.m10(), m.m11(), m.m12(), m.m13(), m.m20(), m.m21(), m.m22(), m.m23(), m.m30(), m.m31(), m.m32(), m.m33()}) b.append(bits(f)).append(' ');
        return b.toString();
    }

    static String of(Matrix3f m) {
        StringBuilder b = new StringBuilder();
        for (float f : new float[] {m.m00(), m.m01(), m.m02(), m.m10(), m.m11(), m.m12(), m.m20(), m.m21(), m.m22()}) b.append(bits(f)).append(' ');
        return b.toString();
    }

    static String of(Vector3f v) {
        return bits(v.x()) + " " + bits(v.y()) + " " + bits(v.z());
    }

    static String of(Quaternionf q) {
        return bits(q.x()) + " " + bits(q.y()) + " " + bits(q.z()) + " " + bits(q.w());
    }

    /** What is drawn, corner by corner. */
    static final class Drawn implements VertexConsumer {
        final StringBuilder said = new StringBuilder();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            said.append("|").append(bits(x)).append(' ').append(bits(y)).append(' ').append(bits(z));
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            said.append(" c").append(red).append(',').append(green).append(',').append(blue).append(',').append(alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            said.append(" t").append(bits(u)).append(',').append(bits(v));
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            said.append(" o").append(u).append(',').append(v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            said.append(" l").append(u).append(',').append(v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            said.append(" n").append(bits(normalX)).append(' ').append(bits(normalY)).append(' ').append(bits(normalZ));
            return this;
        }
    }

    /** A pose changed at random. */
    static void change(PoseStack pose, Random random) {
        float a = random.nextInt(65) / 16.0F - 2, b = random.nextFloat() * 4 - 2, c = random.nextInt(9) - 4;
        switch (random.nextInt(9)) {
            case 0 -> pose.translate(a, b, c);
            case 1 -> pose.translate((double) c, b / 3.0, a);
            case 2 -> pose.scale(b, b, b);
            case 3 -> pose.scale(a, b, 0.5F);
            case 4 -> pose.scale(1, random.nextBoolean() ? -1 : 1, random.nextBoolean() ? -1 : 1);
            case 5 -> pose.rotateAround(AXES[random.nextInt(AXES.length)].rotationDegrees(random.nextInt(24) * 15), a, 0.5F, b);
            case 6 -> pose.pushPose();
            default -> pose.mulPose(AXES[random.nextInt(AXES.length)].rotationDegrees(random.nextBoolean() ? random.nextInt(17) * 45 - 360 : random.nextFloat() * 720 - 360));
        }
    }

    /** A question's name and what answers it. */
    interface Say {
        void p(String key, java.util.concurrent.Callable<Object> call);
    }

    /** PNG files of each kind, made at random: colours with and without alpha, greys, palettes, their depths, their filters. */
    private static final String[] PNGS = {
            "89504e470d0a1a0a0000000d49484452000000050000000608060000000bfb544b000000334944415478da1d8cbb0d835014439d4f098537c850e9d2d15351a56680279648b64817c91330071b1c2e34967d645bf17fc1d8b3702c2bdbdbc6860000003449444154d3a5a79c90a1e984abaf50944f34dae88d60b811bd2ad512b5a0cdcefd00043fdd2b1dfaf2f0f195889f921a95566b073e0037d18a481dd30000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000050000000608060000000bfb544b00000044494441547801017e0081ff00c8c8ffff818b11c811c8c8c800c811cfc8c8d4ff0100009700ff00f100ff2a002cffff004e2cffffc8022cc811c8ff111100c8111111c8ff0025c80045fc92830000004549444154c81103110000ff7bc81100b2ffffc8c5110011ffffff1104c800c8111103ec001132111100e111c811ffc80000c8c85e00a70000ff1111ff11f6001100c810ffc85f6b36570be18cc10000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000140000000a0806000000b4557ee6000000fe4944415478da25523f6ccd61143daf6d0c24e49ac4bfc1423174d1a5613020b1562426dd352f24440c9a182c52031261280b12d28145908ab29c4818a84844130d224f4783549a1ce77caf2fcdf7fdee3df79e7bcefd4040ed074d940a0077b20895837fc8b5f8c5f2ddffbc867ae8cc19ac811e15132745d7ce6901c3ef5c5c1d632fb3a493852e9c75cc2019e9e0884b96518efb620ac79cf747715ecb471050fd10a693c808d080015b3dd11d1319ff4aabc8dfe6c2d4260750b3297225e8be63d153c3be61cb895d24cfeab8b347f7aa5623c2948397cc5619e8fe44d0a75c0f37af2fe6763f7b6165559ebbf5f7f7f7da5e4d47f50f71ca8accf9005ce190198228344c000000fe494441541de2eccd5412fba3e8705a932b8aceb86ad217913c6907776c90966cc282dad4aee9a27ae25c4661b3243caef2e14bda6703558b466cd3c7b8232cfe1d75fd78668aa4c227d57943ef71f73ab70826095687e971fae257cb3ce7e8937c4efe14bb5917ee06f42f3cb53e9b0a7f4f61bf605b4dfb3a9d84dbd4c6fe68037935d1dc44f26aa319b10d9eb6a6831e47b63b9f371253e37d5b7a36d373896acf958389f08d5bd4605c2a3e565b91af4f9dd9d74a3a37ecc1cc67cbe9ba1567fc3c0aa3790356ac6ffde67a89674ee277e9d0527a0cc5da033c467cb89e371aeae7cd55b5d5b2daf04acae7587b3db784166cfb7f8f20219f7a0bfc0793706dbfba6892d10000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000050000000608020000008499c31c0000002c4944415478da0d8ab90980000003e3837d5ac129042b17b17406b71127b070070b211308764e611bc31138c281049441ab73d3420000002d494441548df1b298e9d320bcf5f281f2b148c9d00d4955340715261bf547cb17f6515c5b77206d6249956ed00fa0712c4d7476d00c0000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000004000000050802000000edcfda8c0000000674524e5300110011001144725016000000204944415478da0dc8410d80301404d1056a60fd91d40b0ab8e1a0a908046caa031fc39f642e9967d400000021494441542e4f3965e915376c44c6a89e7bf902be601d6158ae92b4eef2cb7e403fc88e1e7b37f05a820000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000050000000608000000002e900b97000000164944415478da631064f87f429091ebff8913ff9904ff33309c608b39bf0300000016494441543e21a831f1048b84a020907be2bf58883600fa420d648de31ef70000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000009000000050100000000bf28fbc60000000b4944415478da63f87f8291e13f93a041ebc59a0000000c4944415420f37f0616060600285503f24ec6def70000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000007000000050200000000e641b1a50000000b4944415478da63106460343bc1c47012d687750000000c4944415482d9e704cbeb1300180d04a9cfba6d980000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000050000000504000000006df494380000000e4944415478da6310fccfc068cb20c874425068a1fe9f0000000e494441548a599041908581411700232a02ab515290550000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000060000000508000000004333c23a0000000274524e5300111c23edca000000134944415478da05c10901002010c3b0f21898001c9ed0ba229ff46700000013494441541a09905757c7ea0681a3c65e6ac907f4540e91e2a0fc9b0000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000005000000060804000000a1f29cc00000001e4944415478da15893b0d805000c48e8f8193c08c0914b12191a436b0c1521e4bdba4d37cd4940000001f4944415439b7e4c2d889f2406e9d6b2bd9eb828e5160cd9b1103fcee11910f009d20644724b0f30000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000005000000051006000000ddfffaa60000004d4944415478da158e2b0e02410043bb40484858d190906050388ec1197018120c3f07c1af01c3097018384aefc01df01b44e9a899b66fdac14a94b1b992d4d834b4b32a5348a0114540a85d45db4705bb9cc34dc8d60000004e49444154d630fbb1f731412dd970cadcdb2f9a8ea4f22a4d20312b47a9686593e72ce09d8cec1acf8244580bfc34097ef33dea9179a7d83e0ca11e0b013bde1685a75e753e287e30282309e741feb84b538e5b013b250000000049454e44ae426082",
            "89504e470d0a1a0a0000000d49484452000000040000000510000000001756ce440000001b4944415478da636010143c71e2ff7f06c6b527feef6110fcff9fe9bfb0a0e0e9b597410000001b49444154ef138226cc27fe333000a5feb308ee7fc990fa90e13f00daa115c05909c03e0000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000004000000051002000000bd5f06cf000000394944415478da158c3d0e41011804c74fa292d8faddc44d24346834af15859e035050e95dc005640fe01c12f1faf5296736b3e444f43cc06be74de798b1a34b36060000003949444154ee404fd2769fd41ab920fec632fd4f4625b9de44433bf3716e338907d132d1457e2fc8dae111aad0b05aaf50d1ffc19c99d248fc00b1e036cf7358f8650000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000009000000050103000000ad9d542800000006504c54450420bda51856cf8fb1890000000c4944415478da63d0fccf389d81e9ff7f58bb7cd80000000c49444154e66f2758fe2701002f3806e7db89d0ec0000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000009000000050203000000ea3d2ef80000000c504c5445ece95ec9d3d262d522e3bffd269eef440000000274524e5300809b2b4e180000000e4944415478da631064b8c278828181e9c47fbb2bd02f0000000e49444154066675414116064106002fef03d9a0f6af4b0000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000009000000050403000000657ddb5800000030504c54456edec81efee3ebe37c95517b09c8a8dbff11139607f5eae13a6001fe366491a5ad64841240c74f1ce8700c45c8247f259e0290200000001074524e53000a141e28323c46505a646e78828c965c217bc4000000124944415478da63e0116460286764706110fccff4ffc442149104000000134944415489ff0ccc40d6df24168602c12bff0179700a44f4f217210000000049454e44ae426082",
            "89504e470d0a1a0a0000000d494844520000000600000005080300000051866dd400000300504c5445db39133bc7fb0dad694d0d5b174b8880e9fa3a3982468d4104cfd35ef5ea1266381b1bc10dbb767572c5f6ba5b0d2bc59fc49ede057cf04b3f8e52045e75155903279a5b27597dac86054041f75ad487b697a27ecffdb63f86a6e23c568948ea7c834fcdb7c0bc3a861fe79930cd9df9de0a1fb1523f3fb1867e23f0cd344873c3fc50286bf879b0a3411b3ee5ec66010ad08b3b26788c1f3eb32d5927cc7a693a500f5ba10682cbc6b960c47aaf244a1e18e0daaf2071ac5b4c13fc8c9587390b3909130a3cfd85c9084108ed4a1bcf16c4d3d59a8a644b700fa949af104ce1f7b60c26f78c5caf6b0a9009114667e997ec479980d792f2d095547518f62207544634c0fcd4b06396159433d79fd1129c0d4ce6ecbf54ad50773e7ec1b84bc70aa447143727c56b3f1e2829e0bc063d43af7d3d9c69feb2b86f9e2be0b442bdfcefad61e68e27525545bf3ccf9c7440d0320e2ecba40efa14612108cb431b30d44a7c16ecffee287cdf957d7a13cfb48778501edfeb320247ca778487dccb732729b8e24d1213d506ee1fa3438c4b06d2e6b15a8a83e287cd31b0d5f2043ca428033ad145849ca9c591557c78e47374d4cc28ed49c1bf4d16ea9f0a2582fbb2f462b9e04d084c6245e96aed7515f20972c5db510cbfd1b828b18f9130fb34d2e4a7b0ba8cfb370a4db17eaab0814c2a2741fa8809df80863e372df15b3e3ac610650e0b84204fb243dfba1fa882692c86a2f951b27e92cdca10a6469dbe85435da915ecf6485020983ac4000288a26f18eebe8f398a0f2713cb17a37099cbf2901613382d6749f6958ab14dda8c25d51bcb74266d39ec2799e70c02af5f67a5b8b221faa2d420538311df153c08f872e03d46dd6d26d149a3612a435b4fae747d195eb648d5e8b74134713845ac7b7f2a793051591f2f354b70fcc99f83ca895308e8cfb0500f4a027d59cce0e265c27970dcc8f6a5257b787deb2d0b1ff4ea83ad92bdfa32b1a7a6d4275d5123e025cbfca5179946d6d3612a726c590ac8daeb332a50fb453a275829784cd1f659745c052845e09767fbe16b52ff66557c8a543258ab000000144944415478da0dc44101c02000c3c030305073d31c29a0a257ec52940000001549444154708fc34d7e0725f81d8d99efd095167a01ed9d0de444ea3e630000000049454e44ae426082",
            "89504e470d0a1a0a0000000d4948445200000028000000280802000000039c2f3a000005a74944415478da3d580b9cce65163e73112dc531a6992ca6d0d57671c9b8ef12eb5652c92562252bab34fd08bf6e3bdd58b626eb7e6b2d6dd9acca9868578ba9d41c24e4b2764d1b69d5ac4ab65642ce3ecf796986effbe6ffbeefb93ce73997f7133759a03a41bc42545cd4553ae0dd7bced08ee66226ee5cc08f8a1c73fdb97b6d119357b180fd5708dec5d514cb78850473d55e623ed34c7dabb629e1512c419ada3fe4c11910aa19d82a7611642b84394e99bbe9ac37b580667ce20da19dc2e41bd50b71e03756a4b743069e603fc4974226044a7bf3d6d0cfbdcfc2a44cb3d34aa3546d84672895bea3ded46c0e568b2413e649250540563d48ba088a728ebad7d15d3082cff1a2dad8be80cfb0c1e81adf5d86dc0413217933b75978ba542cd7e20722fb88b5ce351ff59566e3089f4d0c68ba5ce627250b5265f949dbe3349bf686ebda65352c2566a6edb01b92b710f70f087d1597b41fa2629b164a8e7f1f20c3f2f7f2440bc74b1d552f2f7759bbc1c31aa70fb090719b14c16b649e3d4b21c6cba88e6abe94c3fc000f88e06b464be55120d8636f43c603ffba3024e7cb5193ddcf5a8d8b4ebd059d0dfcda76de1e6ad6dbf7af1090818cc41cbc50aa54c134fccd50cbe99a8c1dd45957fcd972b3266fa1f18e00ee42f7c94bf8cc654a38ae1b488114b64f830d1798ef577fc9a7e9e02b752276b6959961db25164c59403d04f72f4d824912e4b51f0980d38c35f6ae8625a7187f4a2673a407753d078dbacd05e1b5ff42dfe37fccf2b14aaf75ec1edb17d2cf351d48f95aa63dfdc05ff5847e2d85a4287c102dc0aec0d8bc57f2eb98fae5042253564a036fece18cea2aeef71970b98df7c589376d91d841f3c53c0b866c7259ee44bfde229bbcdb43a3300df0e81ac6cc2b3514a8dc8bf0fa27a115eb7b9e58651fc3e696f0eef03c2c6501cd93dc2b7f26efe0ebebf4b8486ea53058a3bf25814d1632e6b33b3262bd4d9b6972c983ea0c00b36ed9b0523914a842d54652411e67e269d52da2e3b0c1b938c277dc66b3b25d465457065865e2b8b0d92396fc80c762cba497f58b0260b24296ce1d46272041bbbbde87733f153bc9f45263c190fc6f7c769de9b6064adc9a30d3e1d63e7f9ce8d313bcb5f3021b447617fbcdcad4c3d35e70e4e5e46aff6d4b60c2f2059e68710f547f00291318bef031ce582a694c441b08bdc5abb0d6005a2bed4909f399c2dd6d986e8e4c0603b78bf5cf910c1c690535394ebced6bea6889204db0ae513f1941f952edf4a39321652bb18ae214f05b43a2ba131b979ab42c41946800c0cbd4a3f60366fe13e9c37c6646f354545790cbba911c5f3362e4fe74c91766fb8a089cb254c7de913853ca108121ead76b07c6a4db26393e9ecb67fd6eee3644f69bad54d2dce7907ede27caf816a702b5a75898c4b39e69e2dd516599c07695c988d00fd9d791e8f8e09e92f19ae818294af9f40cfa9aa59c516d121cd1e08a6fd0884e8d40fa3edf09dcc62dc1ea108bba5cc22a6b9a1d79061d47a2e8337ada3e2fd5e220a4fb6b3a3a8141a544410eda6751dc4c6f92682ff9a9bf644b0d3cfd568f705f414e709345832f04a456581e353218be2eec66309fae0852938a37300d67c0b88f9994b6870e9da57cdab25bfda87e548de695ea9d34cdad7e03525eb9075b0a9161a20bcd7ead67f2c4bf9ca6f4502cc36f8b78dbcd90fb32368fc7e7414495765a8b9f5d46b50462abdccd42917a6ff8e97675627cb088e4f9fe15ebf4af4a3020c213765efaf900d210bf752df29fb928bb24337a860dd6b7debfdf1601aebcb99662c10a318f85b3cdec7bc25a0bb8fd85d43fdc97f8ae73235cf22e03fd90d777ad2030b40a421f48ed7dc650d5dcae3ce38bc86d7d1510d8b22c89f2dd39da564a590d072bbd215e9f940a7dd5fd2e3b0a730b1f6699fa506b1175f68a66d678aa3380d43fdbc74704ac63844dbb33396e649626d983182afb83051626d90188a6d681cfcbfd9ce889648e740ae237dcaade566b422ae763a0000005a849444154e4631ee4f0b7488e2cc651126f08c221e8db0651dfaadfc0e0d842918f1200e8afd15ae8756fe4b572e6e81916ab6eb2bf59a429bc1ea307838dab458fba0c541d1114bebd165355eb42fa0eb7cb29f462f40f4e373874a8c44b9af5abbec0bde31ab454daa2392bd1d23cda21591ce072f62a5547e5f24351e91ba50d7eba0ed6cae5b04aad3c95f72263ed3b39e710ada2125db10fae9e76a91965cc46e1693f0dbab3b1d844b39e9109662f529f4c0d648a6b904d118d83d89ca9b1597c459484e8f425e5ac1be4b5eab4fde6cf01a1e3999eea13c1f53a432061919c9f863b1da0de17b88a952358bb622c15a95769de28a2487d3a5a46d7d6a298c6ccebb32d3204c2d6da8c51a87ea436829e679f4170f4e81e52155c0c5bc83c49736a95e5a55e285e298b21a303e96ef51e6465f4d752fba7a157e0e02466aecf794efc85f06d098acdc5cc8c8721693b812e3b879532a6a30b9e424b71d9fc0842531228ffd264e9d80abf17a6ae0bfd7a6696c6ef540d88226898674d5789ee251eddf13cd763c88c12641de9b275925cb734456ad475510c121ba53cb1919487ca4af1276de725fe127751997cabf530e1b5577d02b64d1daa5b983236296ae11da9bb0439d2fc6b1ae5cab41b934277339d326cbf24e0e968aa41c3c3385d127ab553981bc3348e6f8cd62ebf2774f9c352c8c5e661a2b2f9863b409e558d645a1289164581886678103f8d2c1f2649af67fa243c2df768328a048a2ee0c7a4b1d9501fc7f8e36e633d5ac2aeebadad9fc76cbc11f2da79147869840466b2c5c481f7e9d6d7c34bd911b7967cfa3bd9c316599b028401715556c0025c9799b7e0329cbd3c7abd7760c44aec704c083137eef7d59190846663eaec8f8097e653b0e53cb5bb547f87d1b6b8e9de1d2c2a2511f9e8d4c739210bbc19130d0abe65537194deea8133466ce2da459ec7ea46f94f7a16edb2304acd669e9c6b612e3b76f09562192eb91625ea98e86c29d7b819302e7e4d40dd14eb07585d678ad586ed8fcda3517d86bba5a427d3300bc97d6bd3f4aed082e00c1b93e6ffba2e77b78c843a439d71727ccabf9969d1e7bd6e2a2a5a966e88319c2de40c316048ccda865a06fa7aeb8ce8f632fe8bce64a1964637c5ff0e935889e519791b36be6f41da13f3198b5726c48cdddfde49d3a8e9a4c32cdb3164e909bf4baa2c8da9a398c67da391c2e686f4be4cb7d410f9eab8b5cbbc1b28fd58e45366c284e02f20c9bacecf5e2af4bc98684431aaf6a580fe1a9754aa4ab749c5a544fb57916ae8576d63483bc8c8e29ea7a9ad448657684edc3373595a250b971079f196abe23ad00a87d76b672bd434905d886b508c52446f1deb14ce0c409fd299d65a26c79cfb2b0b3961a4945e2a18678a604d4537a87c28981875754d3546cad72e8f990a5bb3e703a6deeec57da25c047a697adf1797511c1df85d5cfa6cbddf4ef7a2d26b49dc9ca1f38d9a26637d08e9e5d2faeade31f6d1c3051d6c56cc0cfe76a482a42ebaeb01bb4def1c1c154f7f1137a0227b3e7d950099c58339aab24ecdcad759a17ff1db34350667d87131c32e7204c0454dbe2c2259e6b6b8201a4cea4471e1a2c0e6cccfad140fd60de2e09791d8e79e6efe9079d543318ab83eb0173e1c906afdd6a731573ddd91e0f43f63108bbb8cc67706bbf0f0fa980772b16f9b7783cb7b34f1a479144026452b3c6d653e1c9f5767166a4a63d743619ecd74ff939ff57c876c54ebc610b3c856c57c098d65cce115a9e7e9442f161f511c13a048d7186475a7590db3ff911d6d1a15d8dfe989ca6cd8794aa3eb65992143a74745bf9227b733e9268a3e0d9c700f1a15a3e2a8943812d50ad287d78de62171d98b5e96e6ec79411d5b06db0557a9b99ffb68d54711f13cf9a1314f884bd7ca6cd35b032ca929ba2f4a484c42f707a1d2c8e1f282e8b3364d2a8fc7547be6cb1ca83a200512a357356c1e695103d87cbc88c706591741b8bec1d63760616b193a2f7a420c95ff07d28ecdee7a668e440000000049454e44ae426082"
    };

    static void pictures(Say say) {
        for (int i = 0; i < PNGS.length; i++) {
            byte[] bytes = new byte[PNGS[i].length() / 2];
            for (int k = 0; k < bytes.length; k++) bytes[k] = (byte) Integer.parseInt(PNGS[i].substring(k * 2, k * 2 + 2), 16);
            say.p("png " + i, () -> {
                StringBuilder s = new StringBuilder();
                try (com.mojang.blaze3d.platform.NativeImage image = com.mojang.blaze3d.platform.NativeImage.read(new java.io.ByteArrayInputStream(bytes))) {
                    s.append(image.getWidth()).append('x').append(image.getHeight());
                    for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) s.append(' ').append(Integer.toHexString(image.getPixelRGBA(x, y)));
                    image.setPixelRGBA(1, 2, 0x12345678);
                    s.append(' ').append(image.getPixelRGBA(1, 2)).append(' ');
                    for (int[] out : new int[][] {{-1, 0}, {0, image.getHeight()}, {image.getWidth(), 0}}) {
                        try {
                            s.append(image.getPixelRGBA(out[0], out[1]));
                        } catch (IllegalArgumentException e) {
                            s.append(e.getMessage()).append(' ');
                        }
                    }
                }
                return s;
            });
        }
        say.p("png wrong", () -> {
            try {
                return com.mojang.blaze3d.platform.NativeImage.read(new java.io.ByteArrayInputStream(new byte[40])).getWidth();
            } catch (java.io.IOException e) {
                return e.getClass().getName() + ": " + e.getMessage();
            }
        });
    }

    /** A sound of the probe's, that changes as it goes or not. */
    private static final class Sounding extends net.minecraft.client.resources.sounds.AbstractTickableSoundInstance {
        Sounding(net.minecraft.sounds.SoundEvent event, float volume, float pitch, long seed) {
            super(event, net.minecraft.sounds.SoundSource.BLOCKS, net.minecraft.util.RandomSource.create(seed));
            this.volume = volume;
            this.pitch = pitch;
            this.looping = true;
        }

        @Override
        public void tick() {
            if (volume > 2) stop();
            volume++;
        }
    }

    private static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("m", path);
    }

    static void sounds(Say say) {
        say.p("a sound's file", () -> {
            var s = net.minecraft.client.renderer.texture.HorizonFiles.sound(id("a/b"), 0.5F, 1.5F, 3, 20);
            return s + " " + s.getLocation() + " " + s.getWeight() + " " + s.getAttenuationDistance() + " " + (s.getSound(null) == s) + " " + net.minecraft.client.sounds.SoundManager.EMPTY_SOUND + " "
                    + net.minecraft.client.sounds.SoundManager.INTENTIONALLY_EMPTY_SOUND + net.minecraft.client.sounds.SoundManager.EMPTY_SOUND_LOCATION + net.minecraft.client.sounds.SoundManager.EMPTY_SOUND.getAttenuationDistance();
        });
        for (long seed = 0; seed < 6; seed++) {
            long from = seed;
            say.p("a sound " + seed, () -> {
                var events = new net.minecraft.client.sounds.WeighedSoundEvents(id("many"), from == 0 ? null : "m.subtitle");
                StringBuilder s = new StringBuilder().append(events.getWeight()).append(events.getSubtitle()).append(events.getSound(net.minecraft.util.RandomSource.create(1)));
                for (int i = 0; i < 5; i++) events.addSound(net.minecraft.client.renderer.texture.HorizonFiles.sound(id("s" + i), 0.25F * (i + 1), 0.5F + i * 0.125F, i == 3 ? 0 : i + 1, 16 + i));
                s.append(events.getWeight()).append(' ');
                var random = net.minecraft.util.RandomSource.create(from);
                for (int i = 0; i < 20; i++) s.append(events.getSound(random).getLocation().getPath()).append(' ');
                var manager = net.minecraft.client.renderer.texture.HorizonFiles.sounds(new java.util.HashMap<>(java.util.Map.of(id("many"), events)));
                Sounding sound = new Sounding(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id(from == 5 ? "none" : "many")), 0.7F, 1.1F, from);
                s.append(sound.getSound()).append(sound.canPlaySound()).append(sound.canStartSilent());
                try {
                    s.append(sound.getVolume());
                } catch (NullPointerException e) {
                    s.append("no file yet");
                }
                var found = sound.resolve(manager);
                s.append(found == events).append(sound.getSound()).append(' ').append(sound.getVolume()).append(' ').append(sound.getPitch()).append(sound.isLooping()).append(sound.isStopped());
                for (int i = 0; i < 4; i++) sound.tick();
                return s.append(sound.isStopped()).append(sound.isLooping()).append(sound.getVolume());
            });
        }
    }

    static void ask(Say say) {
        pictures(say);
        sounds(say);
        for (int i = 0; i < AXES.length; i++) {
            Axis axis = AXES[i];
            int number = i * 3 - 7;
            say.p("particles " + number, () -> {
                net.minecraft.client.ParticleStatus s = net.minecraft.client.ParticleStatus.byId(number);
                return s + " " + s.getId() + " " + s.getKey() + " " + s.getCaption() + " " + net.minecraft.client.ParticleStatus.values().length;
            });
            say.p("axis " + i, () -> {
                StringBuilder b = new StringBuilder();
                for (int d = -720; d <= 720; d += 45) b.append(of(axis.rotationDegrees(d))).append(", ");
                return b.append(of(axis.rotation(1.2345F)));
            });
        }
        for (int n = 0; n < 300; n++) {
            int seed = n;
            say.p("pose " + n, () -> posed(seed));
        }
        for (int n = 0; n < 60; n++) {
            int seed = n;
            say.p("turn " + n, () -> turned(seed));
        }
        for (int n = 0; n < 120; n++) {
            int seed = n;
            say.p("model " + n, () -> modelled(seed));
        }
        say.p("model's parts", () -> {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition a = mesh.getRoot().addOrReplaceChild("a", CubeListBuilder.create().addBox(0, 0, 0, 1, 1, 1), PartPose.offset(1, 2, 3));
            a.addOrReplaceChild("under", CubeListBuilder.create(), PartPose.rotation(1, 2, 3));
            mesh.getRoot().addOrReplaceChild("a", CubeListBuilder.create().addBox(0, 0, 0, 2, 2, 2).addBox(0, 0, 0, 3, 3, 3), PartPose.ZERO);
            ModelPart root = LayerDefinition.create(mesh, 64, 32).bakeRoot(), part = root.getChild("a");
            StringBuilder b = new StringBuilder().append(root.isEmpty()).append(part.isEmpty()).append(root.hasChild("a")).append(root.hasChild("b")).append(part.hasChild("under")).append(root.getAllParts().count());
            part.setPos(1, 2, 3);
            part.offsetRotation(new Vector3f(1, 0, 0.5F));
            part.offsetScale(new Vector3f(1, 0, 0.5F));
            PartPose kept = part.storePose();
            b.append(kept.x).append(kept.yRot).append(kept.zRot).append(part.xScale).append(part.zScale);
            part.resetPose();
            b.append(part.x).append(part.zRot).append(part.xScale).append(part.getInitialPose() == PartPose.ZERO);
            root.copyFrom(part.getChild("under"));
            b.append(root.zRot).append(new CubeDeformation(1).extend(2) != null);
            try {
                root.getChild("none");
            } catch (NoSuchElementException e) {
                b.append(e.getMessage());
            }
            return b;
        });
    }

    private static Object posed(int n) {
        Random random = new Random(n);
        PoseStack pose = new PoseStack();
        for (int k = random.nextInt(8); k >= 0; k--) change(pose, random);
        PoseStack.Pose last = pose.last();
        StringBuilder b = new StringBuilder(of(last.pose())).append("; ").append(of(last.normal())).append("; ").append(of(last.transformNormal(0, 1, 0, new Vector3f()))).append("; ")
                .append(of(last.transformNormal(new Vector3f(0.6F, 0, 0.8F), new Vector3f())));
        Drawn drawn = new Drawn();
        drawn.addVertex(last, 0.5F, 1, 0.25F).setNormal(last, 0, 0, -1).setColor(0.25F, 0.5F, 1, 0.999F).setLight(0xF000A0).setOverlay(655360).addVertex(last.pose(), 1, 2, 3);
        Vector4f v = last.pose().transform(new Vector4f(1, 2, 3, 1));
        return b.append(drawn.said).append("; ").append(bits(v.x())).append(' ').append(bits(v.w()));
    }

    private static Object turned(int n) {
        Random random = new Random(1000 + n);
        Quaternionf q = new Quaternionf().rotationXYZ(random.nextFloat() * 7 - 3, random.nextFloat() * 7 - 3, random.nextFloat() * 7 - 3), r = AXES[n % AXES.length].rotationDegrees(n * 37);
        StringBuilder b = new StringBuilder(of(q)).append("; ").append(of(new Quaternionf(q).mul(r))).append("; ").append(of(new Quaternionf(q).rotateZ(1.5F).rotateX(-2).rotateY(0.3F))).append("; ")
                .append(of(new Quaternionf(q).conjugate())).append("; ").append(of(new Quaternionf(q).invert())).append("; ").append(of(new Quaternionf(1, 2, 3, 4).normalize())).append("; ")
                .append(of(q.transform(new Vector3f(1, -2, 3)))).append("; ").append(of(new Vector3f(3, 0, 0.1F).rotate(r))).append("; ")
                .append(of(new Quaternionf().setAngleAxis(n * 0.3F, 0.6F, 0, 0.8F))).append("; ").append(of(new Quaternionf().rotationZYX(1, n * 0.1F, -3))).append(new Quaternionf(q).equals(q)).append(q.hashCode())
                .append("; ").append(of(new Matrix3f().set(q))).append("; ").append(of(new Matrix4f().translate(1, 2, 3).rotate(q).mul(new Matrix4f().scale(1, 2, 3).rotate(r))));
        return b;
    }

    private static final String[] NAMES = {"a", "lid", "left_wing", "Rod2", "bottom", "a_very_long_part", "x", "7"};

    private static float some(Random random) {
        return random.nextBoolean() ? random.nextInt(33) - 16 : random.nextInt(320) / 10.0F - 16;
    }

    /** A box in each of the ways one may be added. */
    private static void box(CubeListBuilder cubes, Random random) {
        float x = some(random), y = some(random), z = some(random), w = random.nextInt(12), h = random.nextInt(20) / 2.0F, d = 1 + random.nextInt(5);
        cubes.texOffs(random.nextInt(64), random.nextInt(32)).mirror(random.nextInt(3) == 0);
        CubeDeformation grow = random.nextBoolean() ? new CubeDeformation(random.nextFloat()) : new CubeDeformation(0.1F, -0.25F, some(random)).extend(0.5F);
        switch (random.nextInt(9)) {
            case 0 -> cubes.addBox("named", x, y, z, (int) w, (int) h, (int) d, grow, 3, 5);
            case 1 -> cubes.addBox("named", x, y, z, (int) w, (int) h, (int) d, 7, 9);
            case 2 -> cubes.addBox(x, y, z, w, h, d, EnumSet.of(Direction.UP, random.nextBoolean() ? Direction.WEST : Direction.SOUTH));
            case 3 -> cubes.addBox("named", x, y, z, w, h, d);
            case 4 -> cubes.addBox("named", x, y, z, w, h, d, grow);
            case 5 -> cubes.addBox(x, y, z, w, h, d, random.nextBoolean());
            case 6 -> cubes.addBox(x, y, z, w, h, d, grow, 0.5F, 2);
            case 7 -> cubes.addBox(x, y, z, w, h, d, grow);
            default -> cubes.addBox(x, y, z, w, h, d);
        }
    }

    private static void parts(PartDefinition under, Random random, int deep) {
        for (int k = random.nextInt(4); k >= 0; k--) {
            CubeListBuilder cubes = CubeListBuilder.create();
            for (int b = random.nextInt(3); b > 0; b--) box(cubes, random);
            PartPose pose = switch (random.nextInt(4)) {
                case 0 -> PartPose.ZERO;
                case 1 -> PartPose.offset(some(random), some(random), some(random));
                case 2 -> PartPose.rotation(random.nextFloat() * 6 - 3, 0, random.nextFloat() * 6 - 3);
                default -> PartPose.offsetAndRotation(some(random), some(random), some(random), 0, random.nextFloat() * 6 - 3, 1.5707964F);
            };
            PartDefinition made = under.addOrReplaceChild(NAMES[random.nextInt(NAMES.length)], cubes, pose);
            if (deep > 0 && random.nextBoolean()) parts(made, random, deep - 1);
        }
    }

    private static Object modelled(int n) {
        Random random = new Random(2000 + n);
        MeshDefinition mesh = new MeshDefinition();
        parts(mesh.getRoot(), random, 2);
        ModelPart root = LayerDefinition.create(mesh, 16 << random.nextInt(4), 16 << random.nextInt(4)).bakeRoot();
        PoseStack pose = new PoseStack();
        for (int k = random.nextInt(4); k > 0; k--) change(pose, random);
        ModelPart[] all = root.getAllParts().toArray(ModelPart[]::new);
        ModelPart one = all[random.nextInt(all.length)];
        switch (random.nextInt(5)) {
            case 0 -> one.visible = false;
            case 1 -> one.skipDraw = true;
            case 2 -> {
                one.xScale = 0.5F;
                one.setRotation(0.3F, 0, 1);
            }
            default -> {
            }
        }
        Drawn drawn = new Drawn();
        if (random.nextBoolean()) root.render(pose, drawn, 0xF000F0, 0xA0000, 0x80FF4020);
        else root.render(pose, drawn, 0xA00030, 0x30005);
        StringBuilder paths = new StringBuilder();
        root.visit(pose, (at, path, index, cube) -> paths.append(path).append('#').append(index).append(' ').append(bits(cube.minX)).append(bits(cube.maxY)).append(bits(at.pose().m30())).append(' '));
        return drawn.said.append("; ").append(paths);
    }
}

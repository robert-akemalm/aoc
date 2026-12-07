package aoc2026;

import java.util.*;
import java.util.stream.Collectors;

public class Day7 {
    private static void a(Input input) {
        Map<String, Named> nameToInstruction = new HashMap<>();
        for (Named instruction : input.instructions) {
            nameToInstruction.put(instruction.name(), instruction);
        }
        At shovel = calculate("SHOVEL", nameToInstruction);
        System.out.println(shovel.x + "," + shovel.y);
    }

    private static At calculate(String name, Map<String, Named> nameToInstruction) {
        Named instruction = nameToInstruction.get(name);
        if (instruction instanceof At at) {
            return at;
        }
        if (instruction instanceof From from) {
            At fromAt = calculate(from.from, nameToInstruction);
            At nameAt = new At(name, fromAt.x + from.dx, fromAt.y + from.dy);
            nameToInstruction.put(instruction.name(), nameAt);
            return nameAt;
        } else if (instruction instanceof Between between) {
            At aAt = calculate(between.a, nameToInstruction);
            At bAt = calculate(between.b, nameToInstruction);
            At nameAt = new At(name, (aAt.x + bAt.x) / 2, (aAt.y + bAt.y) / 2);
            nameToInstruction.put(name, nameAt);
            return nameAt;
        }
        throw new IllegalStateException();
    }

    private static void b(Input input) {
        Set<String> allNames = new HashSet<>();
        for (Named n : input.instructions) {
            allNames.add(n.name());
            if (n instanceof From f) {
                allNames.add(f.from);
            }
            if (n instanceof Between b) {
                allNames.add(b.a);
                allNames.add(b.b);
            }
        }

        List<String> names = allNames.stream().sorted().toList();
        int n = names.size();
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < n; i++){
            index.put(names.get(i), i);
        }

        double[][] m = new double[input.instructions.size()][n + 2];

        int r = 0;
        for (Named instruction : input.instructions) {
            if (instruction instanceof At(String name, int x, int y)) {
                m[r][index.get(name)] = 1;
                m[r][n] = x;
                m[r][n + 1] = y;
            } else if (instruction instanceof From(String name, int dx, int dy, String from)) {
                m[r][index.get(name)] = 1;
                m[r][index.get(from)] = -1;
                m[r][n] = dx;
                m[r][n + 1] = dy;
            } else if (instruction instanceof Between(String name, String a, String b)) {
                m[r][index.get(name)] = 2;
                m[r][index.get(a)] = -1;
                m[r][index.get(b)] = -1;
            }
            r++;
        }

        int[] pivotRow = new int[n];
        Arrays.fill(pivotRow, -1);
        int row = 0;

        for (int col = 0; col < n && row < m.length; col++) {
            int best = row;
            for (int i = row + 1; i < m.length; i++) {
                if (Math.abs(m[i][col]) > Math.abs(m[best][col])) {
                    best = i;
                }
            }
            if (Math.abs(m[best][col]) < 1e-9) {
                continue;
            }

            double[] tmp = m[row];
            m[row] = m[best];
            m[best] = tmp;

            double divisor = m[row][col];
            for (int j = col; j < n + 2; j++) {
                m[row][j] /= divisor;
            }

            for (int i = 0; i < m.length; i++) {
                if (i == row) {
                    continue;
                }
                double factor = m[i][col];
                for (int j = col; j < n + 2; j++)
                    m[i][j] -= factor * m[row][j];
            }

            pivotRow[col] = row++;
        }

        int x = index.get("X");
        int p = pivotRow[x];


        System.out.printf("%.0f,%.0f%n", m[p][n], m[p][n + 1]);
    }

    interface Named {
        String name();
    }

    record At(String name, int x, int y) implements Named {
    }

    record From(String name, int dx, int dy, String from) implements Named {
    }

    record Between(String name, String a, String b) implements Named {
    }

    record Input(List<Named> instructions) {
        static Input parse(String input) {
            List<Named> instructions = new ArrayList<>();
            List<String> lines = input.lines().toList();
            for (String line : lines) {
                String name = line.substring(0, line.indexOf(" "));
                int[] xy = Util.extractInts(line);
                if (line.contains(" is at ")) {
                    instructions.add(new At(name, xy[0], xy[1]));
                } else if (line.contains(" from ")) {
                    String from = line.substring(line.lastIndexOf(" ") + 1);
                    instructions.add(new From(name, xy[0], xy[1], from));
                } else if (line.contains(" between ")) {
                    String[] parts = line.split(" ");
                    instructions.add(new Between(name, parts[parts.length - 3], parts[parts.length - 1]));
                }
            }
            return new Input(instructions);
        }
    }

    private static final String TEST_INPUT =
            "A is at 10606,13707\n" +
                    "B is +17,-161 from A\n" +
                    "C is -91,+60 from D\n" +
                    "E is at 10379,13888\n" +
                    "G is +0,-0 from H\n" +
                    "SHOVEL is between F and C\n" +
                    "F is at 9960,13817\n" +
                    "D is between E and B";

    private static final String INPUT =
            "MPCHK is +94,-56 from SRT\n" +
                    "MJDR is between DT and MSDBRQ\n" +
                    "MJRRK is +48,+169 from NPJMQM\n" +
                    "KQVQH is between FRFRMR and DVQP\n" +
                    "DVKS is +252,-82 from GJBC\n" +
                    "FR is -159,-29 from GG\n" +
                    "JH is between BR and RKKWV\n" +
                    "GMTQD is at 9940,17657\n" +
                    "GWJ is +77,+106 from JMKMF\n" +
                    "PMTJGV is between GHQGS and NTSPFR\n" +
                    "MQD is at 14968,17490\n" +
                    "RKJ is between TV and SPNVSG\n" +
                    "GQJ is +103,+37 from GQ\n" +
                    "FVCV is -303,-118 from CK\n" +
                    "NTV is between FGTVK and FHCFPR\n" +
                    "QHHHW is +213,-99 from CQRRPN\n" +
                    "NHF is between TGBT and FJJ\n" +
                    "TQN is between VK and PWTGS\n" +
                    "CBC is +41,+86 from BTTGCW\n" +
                    "CFVQ is at 9913,18613\n" +
                    "KBMC is at 11378,16492\n" +
                    "TMVFS is +16,+154 from RS\n" +
                    "NQ is between CMQBCJ and GMKPQ\n" +
                    "TSB is between QH and SCPVB\n" +
                    "RWJJSD is between VHNWJ and DQHB\n" +
                    "BCGRKD is between KJK and HFSV\n" +
                    "RQVHTJ is +70,+197 from MQBJQD\n" +
                    "JCFSCN is between FBWNKS and WN\n" +
                    "MBKMCB is between FGBB and MHTN\n" +
                    "GKT is -212,-69 from WWTR\n" +
                    "RKJ is at 11377,17304\n" +
                    "THMB is +82,-226 from HHJGQ\n" +
                    "GKT is -212,-69 from WJQTR\n" +
                    "WCWFG is -213,+364 from BTD\n" +
                    "WMBVNB is between TFNKHQ and DTN\n" +
                    "GQP is between GHHH and NRTD\n" +
                    "VHVNJ is at 11193,17384\n" +
                    "DK is between WWGHBT and QMFC\n" +
                    "VV is between JDK and FWF\n" +
                    "VCCN is between SWQWP and MQHB\n" +
                    "JJH is -262,-143 from NN\n" +
                    "GHGTQW is +9,-119 from CGTK\n" +
                    "FGBB is -24,+100 from WJDM\n" +
                    "BWS is between PVM and QCDJK\n" +
                    "GKGH is between NTHTK and DSH\n" +
                    "NSWTM is at 15138,18416\n" +
                    "DRN is between RKJKSR and WHFR\n" +
                    "WJDFS is +385,+99 from NH\n" +
                    "FHCFPR is between JM and KPTVB\n" +
                    "MMMK is -78,+228 from VWN\n" +
                    "NPJSH is between QCT and SDBRMF\n" +
                    "PPWGRM is at 10383,17234\n" +
                    "RBHDV is between VBWG and VHVNJ\n" +
                    "MQBJQD is between PRJWH and VDDHQF\n" +
                    "KGC is between NGTN and TGR\n" +
                    "MSTDH is -364,-106 from KJQM\n" +
                    "NTP is between THHCVK and JTBPM\n" +
                    "HQNTVR is between TSPNC and CQRRPN\n" +
                    "KS is between TNFB and MN\n" +
                    "PKS is +37,+133 from NRTD\n" +
                    "KV is -14,+118 from MCVM\n" +
                    "NDWK is +156,-273 from VWWRVN\n" +
                    "QKWW is between WHVN and QQFK\n" +
                    "RKKWV is between WRDTPR and SRTNPV\n" +
                    "TMSSBQ is at 10295,17696\n" +
                    "BDT is between ST and M\n" +
                    "SCDQQ is between FHB and CJ\n" +
                    "VKVG is -196,+43 from HKVP\n" +
                    "RCKFHN is +167,+35 from DKGCQT\n" +
                    "SSMQN is at 14986,18483\n" +
                    "MTDCK is between DGGQD and WGRT\n" +
                    "JSDQPN is between MHQNV and SDTFT\n" +
                    "KBBR is +167,-279 from QQGH\n" +
                    "RHHRSP is at 10990,16157\n" +
                    "FJMNSN is between J and MTHJTW\n" +
                    "FNTDQ is between GDC and WFCF\n" +
                    "VHGM is at 10600,17221\n" +
                    "JSJH is between QSWBMD and DHJ\n" +
                    "DSH is between BS and HQF\n" +
                    "SBBP is between KM and QSMWV\n" +
                    "QQFK is between CQFBVF and CCQGHB\n" +
                    "PFDN is between VD and RMBH\n" +
                    "BRS is between KDFJB and NQVWBQ\n" +
                    "RV is +60,-376 from MW\n" +
                    "DVDKT is at 15043,18242\n" +
                    "PVPH is +101,-61 from BWS\n" +
                    "JTDC is -244,-62 from QGRFVT\n" +
                    "FMDTC is between THM and VNQQ\n" +
                    "BCGRKD is between HFSV and WFD\n" +
                    "NHGDBR is between CFMT and KJWMTH\n" +
                    "VWP is between MTTBKP and RMG\n" +
                    "RTG is between RNFDWK and BDT\n" +
                    "D is between MCS and FWFKWW\n" +
                    "HHBW is -53,+144 from NCTKW\n" +
                    "BQDDH is -302,-255 from SBBP\n" +
                    "THJP is -208,+182 from CTQTWN\n" +
                    "PV is between HJCMHM and DNRQRS\n" +
                    "KGF is between GH and VMBD\n" +
                    "NDWG is +217,-47 from GTTT\n" +
                    "VHW is -108,+42 from RH\n" +
                    "MN is between JBQWG and NHF\n" +
                    "PPJR is between BDNHV and KFRTN\n" +
                    "CDWJP is -190,-123 from TJFTQV\n" +
                    "PRPBKR is +173,-273 from PJJ\n" +
                    "VK is at 15598,18022\n" +
                    "NGKQWQ is at 15083,18805\n" +
                    "BVFVP is -189,-149 from BTTGCW\n" +
                    "RQRQR is -191,-181 from DMWVMT\n" +
                    "HTH is at 9947,17106\n" +
                    "TT is -96,-79 from WM\n" +
                    "VJH is between CN and QMJC\n" +
                    "DVQP is -282,+274 from SCB\n" +
                    "TKBV is +172,-259 from BBPR\n" +
                    "DFJTC is between G and RKCN\n" +
                    "WNDHQ is between FGVK and HSHNW\n" +
                    "KNHNRP is between JCTPJP and WG\n" +
                    "QPWBR is between TSQS and NRG\n" +
                    "MBTVVS is +128,-199 from TKBV\n" +
                    "FTHDWC is +307,-54 from CHWPN\n" +
                    "CFVQ is between WTMV and FPQJRP\n" +
                    "RFTP is between SCPVMH and CHDM\n" +
                    "THJP is between RCCNVT and VHGM\n" +
                    "NWR is -14,+118 from MCVM\n" +
                    "CHJJ is between HJFCDK and KG\n" +
                    "TWDQP is +31,+32 from BRMPG\n" +
                    "MP is -205,+33 from DWGTBR\n" +
                    "SCPVB is between WFVFTN and SCB\n" +
                    "QCDJK is +313,-192 from QTCPV\n" +
                    "WHMBV is between RWFWJK and GQJ\n" +
                    "NCCG is at 11305,17198\n" +
                    "NDWK is between DQ and BFB\n" +
                    "NBFF is at 10613,16798\n" +
                    "CW is at 14832,18179\n" +
                    "QK is +88,-406 from MPMCRC\n" +
                    "RJKCRJ is -86,-19 from PMTJGV\n" +
                    "VG is between RQMQM and FHB\n" +
                    "WFVFTN is +282,-274 from FRFRMR\n" +
                    "QTJ is between QMHNBN and KRV\n" +
                    "KMR is +115,-318 from QSBTMN\n" +
                    "WWND is -177,+45 from NNKNQV\n" +
                    "PBG is +45,+68 from HK\n" +
                    "GKQ is between CD and RMDJ\n" +
                    "HMBKFV is -370,-16 from DWBSB\n" +
                    "JTBPM is at 10925,17248\n" +
                    "GCF is between DD and KMVHFQ\n" +
                    "TJK is at 14731,18815\n" +
                    "DHMCJ is -316,+93 from HFGSP\n" +
                    "WGP is -423,+244 from NBQMB\n" +
                    "PHVM is at 15056,18421\n" +
                    "MHDBPV is between MMVD and MFC\n" +
                    "DWP is between QTHC and VDS\n" +
                    "TNFB is -23,-32 from GWN\n" +
                    "VTNQKB is between TCTH and HN\n" +
                    "SPG is -100,+47 from BVFVP\n" +
                    "NCBHMK is -167,+263 from MGS\n" +
                    "CMQ is between JW and TD\n" +
                    "RQRQR is between JNB and RGS\n" +
                    "GVRJPF is at 15203,17671\n" +
                    "BQK is between SVSKNB and FR\n" +
                    "QGRFVT is -5,+9 from QJC\n" +
                    "TW is +173,-273 from PJJ\n" +
                    "QFGPNJ is between KBBR and RM\n" +
                    "WCMNQD is between CHDM and SCPVMH\n" +
                    "SWQWP is at 14827,18161\n" +
                    "PNDGS is +167,-98 from JBMQ\n" +
                    "WKGW is between KFF and JTMNR\n" +
                    "PGPCKC is between DRJ and CDVVN\n" +
                    "MCVFB is between TMSSBQ and PPWGRM\n" +
                    "WS is -149,+155 from CGBF\n" +
                    "NSFDPN is between HWMB and KQVQH\n" +
                    "KBMC is between BCM and HPN\n" +
                    "VQDJM is +78,+210 from BDG\n" +
                    "SBBBH is at 9531,18715\n" +
                    "BWMSHC is between RMWN and SGPQ\n" +
                    "NDQ is between PBKW and QPKRP\n" +
                    "RSJ is between BQJVWG and BSDPJ\n" +
                    "JDWN is +112,-54 from CHJJ\n" +
                    "BP is between KG and HJFCDK\n" +
                    "MVVH is between SWQ and DRNSQ\n" +
                    "TGQ is between JHDP and MHDBPV\n" +
                    "DMFTSB is between VSTN and TNRK\n" +
                    "SNJ is +54,+159 from VJDTP\n" +
                    "TBG is +191,+146 from GBTMR\n" +
                    "DKSJ is -167,-35 from NGMBQ\n" +
                    "MGHQWT is +44,-253 from BK\n" +
                    "CMQNQK is +147,+79 from FC\n" +
                    "NW is between QMJC and GMGBP\n" +
                    "HWSMN is -352,+131 from MBSC\n" +
                    "CDWJP is -120,+72 from PVW\n" +
                    "BBPR is at 14156,18133\n" +
                    "DSDPWW is between MNR and NWQC\n" +
                    "PCB is between SDBRMF and QDNSH\n" +
                    "DBCWKD is at 14294,18530\n" +
                    "QNPK is +313,+17 from QFWSMN\n" +
                    "HFGSP is at 15115,17988\n" +
                    "RCP is at 10234,17160\n" +
                    "MKSCR is between HR and HPJH\n" +
                    "KCF is -159,+95 from VFHH\n" +
                    "VH is -38,+81 from RD\n" +
                    "SPCKF is at 9807,17359\n" +
                    "DC is +251,-179 from CW\n" +
                    "NP is between NGKQWQ and TWP\n" +
                    "VFQH is between NM and SH\n" +
                    "QKWW is at 10688,17380\n" +
                    "TCTH is between BTT and NSPHCC\n" +
                    "MCS is at 15781,18472\n" +
                    "WJG is -66,-387 from JGSKNS\n" +
                    "FVQVVG is between TDBPPQ and NPWSC\n" +
                    "NH is between SGPJPV and SRPK\n" +
                    "HRKH is +327,-92 from PM\n" +
                    "TGR is +110,+56 from MPCHK\n" +
                    "VRFQCD is -114,-221 from HJFTRD\n" +
                    "BWQSN is -8,+69 from QJQRJN\n" +
                    "NSFDPN is between FKC and HHJGQ\n" +
                    "BBSWP is between SHMC and BJBBJ\n" +
                    "MHFTPV is between SKSMR and FVQVVG\n" +
                    "DFVWN is between NQVWBQ and KDFJB\n" +
                    "QSMWV is at 10615,16490\n" +
                    "CKCK is -31,-92 from GQP\n" +
                    "JC is -5,-176 from RVGFJ\n" +
                    "HWMB is at 11528,17021\n" +
                    "SHB is +116,-313 from BB\n" +
                    "KWMGG is between H and KVHMGP\n" +
                    "TFGS is between MJSTW and QCSKF\n" +
                    "PSCVWJ is -67,+28 from RDN\n" +
                    "SNJ is +59,-18 from VWGPCM\n" +
                    "HJCMHM is +351,+39 from WVPVF\n" +
                    "NPWSC is -64,+41 from DRJ\n" +
                    "GFHKMT is at 15203,18108\n" +
                    "PCRNHH is between MV and KPDD\n" +
                    "MT is between MMFMQB and GKJM\n" +
                    "QKWW is between KNQ and RGVMMF\n" +
                    "KW is -11,-234 from RBKRG\n" +
                    "SHOVEL is between C and MJ\n" +
                    "PHK is at 9590,18146\n" +
                    "JTDC is -244,-62 from NFKNPQ\n" +
                    "DMC is +113,-173 from VSV\n" +
                    "VGHF is between GH and WKHJ\n" +
                    "QB is between BMVVSN and NTVBQB\n" +
                    "PVSCPG is +176,-45 from PND\n" +
                    "FGRRH is +108,-54 from MGHQWT\n" +
                    "RMPWR is between PGQ and QFFD\n" +
                    "BHT is -28,-341 from WRFRF\n" +
                    "BBC is +351,-269 from WFD\n" +
                    "CVWV is +90,-210 from SDHJHQ\n" +
                    "HFVJ is at 14754,18225\n" +
                    "KV is -162,+43 from SDBRMF\n" +
                    "HWND is -16,-79 from HFCJVD\n" +
                    "QGKM is between JWJGRS and GQ\n" +
                    "MGHQWT is between WHC and NKGMMP\n" +
                    "QHHHW is +88,-406 from MPMCRC\n" +
                    "FH is between NQTK and GFDHF\n" +
                    "HFGTN is +159,+24 from BQD\n" +
                    "WNVN is at 14523,18587\n" +
                    "BTT is between BH and RDVBS\n" +
                    "DRWNQ is between SGPJPV and SRPK\n" +
                    "BDD is between GKQ and SBH\n" +
                    "FS is +192,+106 from DSBG\n" +
                    "FMQS is +162,+70 from NSCG\n" +
                    "NKGMMP is +128,+50 from DRNSQ\n" +
                    "CDVVN is -114,+16 from JGP\n" +
                    "FGJWJN is between MHCKK and JH\n" +
                    "FKC is -82,+226 from DV\n" +
                    "NDQ is between SN and QQFR\n" +
                    "JRDR is -21,+151 from QDRS\n" +
                    "GB is between VGB and JW\n" +
                    "RDVBS is -225,-26 from BJBBJ\n" +
                    "GMKPQ is between VNBPRD and DVBHT\n" +
                    "MVVH is -217,-239 from KVBQ\n" +
                    "BCM is at 11635,16247\n" +
                    "FWJDQ is between QS and VTH\n" +
                    "SHB is -46,-296 from SDD\n" +
                    "DW is at 11023,16816\n" +
                    "KCF is -159,+95 from RWN\n" +
                    "GP is between KB and JBQWPG\n" +
                    "B is at 14241,18825\n" +
                    "CP is -190,-123 from TJFTQV\n" +
                    "PCTBS is between DHMCJ and PSCVWJ\n" +
                    "HKRV is between NMPFK and MCDKVS\n" +
                    "KHJV is at 10293,18002\n" +
                    "JTMNR is +460,-20 from MBTVVS\n" +
                    "BGRCB is between NNKNQV and WDS\n" +
                    "CMQNQK is -370,-16 from DWBSB\n" +
                    "FK is between RDB and BV\n" +
                    "MBC is -327,+92 from PTJNMJ\n" +
                    "QQGH is at 14225,18866\n" +
                    "RVGFJ is -101,-116 from HKRV\n" +
                    "WPMTH is between CHDM and JDWN\n" +
                    "QPWBR is -120,+72 from PVW\n" +
                    "FH is at 10275,18050\n" +
                    "PR is +16,-209 from TMVFS\n" +
                    "JSM is at 10697,16712\n" +
                    "BQDDH is -302,-255 from RMFW\n" +
                    "HWW is +85,-60 from PGPCKC\n" +
                    "PNKNBS is between VCH and MPNVHQ\n" +
                    "GTFDC is at 14447,19435\n" +
                    "VMGBRR is at 10143,17623\n" +
                    "GBGFV is at 10983,16487\n" +
                    "GMMSW is between CF and GBT\n" +
                    "BM is +176,-45 from PND\n" +
                    "RMWN is +21,-72 from QQNCGT\n" +
                    "QMJC is between QQFR and SN\n" +
                    "JRJRC is between RRF and HJJ\n" +
                    "GHHH is between DNMQP and FSS\n" +
                    "VFQH is between QMW and CCSKBG\n" +
                    "VBPDH is -16,+106 from PR\n" +
                    "TSTWH is +24,-100 from MHTN\n" +
                    "CSTMDP is at 15186,17815\n" +
                    "WWND is -177,+45 from BVDKDK\n" +
                    "FKQNJH is -315,+15 from JSDQPN\n" +
                    "DRN is between RJQGN and WHFR\n" +
                    "PP is -162,+312 from BSDPJ\n" +
                    "PVKNBT is between MKSCR and DC\n" +
                    "WVPVF is at 15064,17837\n" +
                    "BS is at 15343,17253\n" +
                    "CGG is -19,+102 from RWTT\n" +
                    "VKVG is -196,+43 from JCFSCN\n" +
                    "QMW is at 9609,19054\n" +
                    "KFF is between PVKNBT and MJRVBQ\n" +
                    "DTWCN is between MMVD and MFC\n" +
                    "RBHDV is -74,-26 from FQT\n" +
                    "WQ is between HRR and GS\n" +
                    "WN is +187,+47 from RQMQM\n" +
                    "TDCVDV is between CMCSG and JSJ\n" +
                    "NFFR is -183,-227 from DRWNQ\n" +
                    "MTHJTW is between RTG and N\n" +
                    "SHMGQG is -135,+46 from NGMBQ\n" +
                    "KT is +112,+142 from MT\n" +
                    "QD is +116,-313 from BB\n" +
                    "WWCPK is between DV and THMB\n" +
                    "DK is at 11024,16598\n" +
                    "JSDQCF is +59,-353 from FMH\n" +
                    "WP is between MNR and NWQC\n" +
                    "RBPMHF is at 15037,17848\n" +
                    "HDTTRG is at 11092,16344\n" +
                    "PPMS is at 10156,17200\n" +
                    "SM is -282,+1 from WC\n" +
                    "Q is +161,+143 from GTTT\n" +
                    "GPWJH is between B and GTFDC\n" +
                    "NKHPCC is at 10415,17283\n" +
                    "PCG is +116,-298 from GHHH\n" +
                    "GVP is between BQSS and MHCKK\n" +
                    "VTHB is +4,+251 from KWDF\n" +
                    "WFVM is between RRF and FWTBP\n" +
                    "HSKJB is between QCSKF and VSG\n" +
                    "CMQ is between DTWCN and TD\n" +
                    "JBQWG is between MMCQ and FFMWG\n" +
                    "PBSQF is -74,-26 from FQT\n" +
                    "VSV is -44,+370 from HFGTN\n" +
                    "HWW is +85,-60 from TRPB\n" +
                    "RNFDWK is between FHK and FVKG\n" +
                    "JRDR is -249,-78 from VGMKN\n" +
                    "WMBVNB is between DTN and JC\n" +
                    "QT is +235,+9 from PNRJCT\n" +
                    "RWTT is between PHNGSN and KGC\n" +
                    "MH is +28,+341 from NFRGV\n" +
                    "MHQNV is at 15136,18458\n" +
                    "JGSKNS is between MJVM and JS\n" +
                    "JWJGRS is -103,-37 from RWFWJK\n" +
                    "VH is -38,+81 from HFVNK\n" +
                    "TDCVDV is between VNRTVK and BTJTWH\n" +
                    "SPG is between BTR and QMFC\n" +
                    "RBKRG is between JQVJG and MSVNN\n" +
                    "HQF is at 15007,17607\n" +
                    "K is -122,-1 from KW\n" +
                    "FCHNFV is between WWRQH and PVSCPG\n" +
                    "GNT is +181,-133 from SKCHQQ\n" +
                    "DNRQRS is at 15209,18434\n" +
                    "JPBN is at 10464,17353\n" +
                    "RPNVCP is between WNCJT and FQMT\n" +
                    "JWWN is -99,+2 from TGD\n" +
                    "FKGK is -91,+73 from PBSQF\n" +
                    "WS is at 9684,17733\n" +
                    "TKKFVC is +395,-234 from QNRSCT\n" +
                    "NPJMQM is at 14933,18018\n" +
                    "CFTBNG is +103,-179 from HRTRV\n" +
                    "QJH is at 10600,17207\n" +
                    "HJTK is between MBRCRP and WRWG\n" +
                    "QGBCH is at 10705,17299\n" +
                    "SBH is at 10864,17578\n" +
                    "DPJ is -230,-100 from QKDTD\n" +
                    "FTHDWC is between VNQG and DPJ\n" +
                    "W is at 15222,17373\n" +
                    "PFDN is between VD and NKH\n" +
                    "MFWCS is -331,+241 from DFVWN\n" +
                    "QSSG is at 14932,17383\n" +
                    "TP is between MP and BFFGFH\n" +
                    "FBTBD is +77,-41 from HSVQQ\n" +
                    "WVJP is between CTR and THSJ\n" +
                    "JDWN is +112,-54 from GHGTQW\n" +
                    "CBQ is at 10634,16348\n" +
                    "BWQSN is between HJFQNH and NB\n" +
                    "PHK is between GN and VMTTR\n" +
                    "RMPWR is +71,-275 from QH\n" +
                    "GMKPQ is +433,+14 from TSQS\n" +
                    "KND is between VMBNTR and NHGDBR\n" +
                    "GMTQD is +101,-61 from BWS\n" +
                    "CFTBNG is +103,-179 from KNQ\n" +
                    "GSPKJ is +132,+41 from NW\n" +
                    "JSJH is between NQ and QSWBMD\n" +
                    "BRMPG is between HSHQ and VWVGRB\n" +
                    "FNTDQ is between KJDBHN and NS\n" +
                    "BTTGCW is +315,-119 from HSC\n" +
                    "JG is at 11425,16897\n" +
                    "NCQ is +2,+321 from GBTMR\n" +
                    "FCHNFV is between WWRQH and P\n" +
                    "DD is between PBKW and QPKRP\n" +
                    "RKR is between TK and BKPB\n" +
                    "HSHNW is between VHW and MPGGCW\n" +
                    "WJG is -66,-387 from NKHPCC\n" +
                    "WTJG is at 11274,16846\n" +
                    "KT is between SRTNPV and WRDTPR\n" +
                    "PQDHRN is +44,-253 from BK\n" +
                    "GQJ is -50,+312 from QM\n" +
                    "HC is at 15104,19046\n" +
                    "KJWFN is -303,-118 from CK\n" +
                    "QNRSCT is at 14411,19104\n" +
                    "HMP is +235,+9 from PNRJCT\n" +
                    "NHHM is between NR and FCWB\n" +
                    "DFJTC is between NT and MPWR\n" +
                    "SPG is -100,+47 from GHQGS\n" +
                    "JH is between VSTN and TNRK\n" +
                    "BM is between HJJ and RRF\n" +
                    "NNB is -258,-144 from DSFKN\n" +
                    "HTH is between QD and BQTK\n" +
                    "WQBT is between SH and NM\n" +
                    "TFGS is at 9757,17191\n" +
                    "TBP is between SHGJCJ and RKBVNN\n" +
                    "ST is +52,-13 from VBPDH\n" +
                    "GMMSW is between VWVGRB and GBT\n" +
                    "R is between MKH and WH\n" +
                    "WP is -196,-84 from MSTDH\n" +
                    "BNJ is between DBCWKD and GPWJH\n" +
                    "FWTBP is between SMGDB and SGPQ\n" +
                    "THMB is between SRM and GS\n" +
                    "JVDGCN is +184,-173 from MFWCS\n" +
                    "FJQMB is between WCMNQD and VQDJM\n" +
                    "QS is between SBMHW and HD\n" +
                    "HFVNK is between JNB and RGS\n" +
                    "HJFQNH is +70,+26 from QSBTMN\n" +
                    "BVTP is between WJDM and TSTWH\n" +
                    "SWQ is -128,-50 from WNKWT\n" +
                    "DSBG is between GV and BSDPJ\n" +
                    "J is -117,-56 from QNPK\n" +
                    "MHFTPV is between PB and SKSMR\n" +
                    "TBSC is -53,-162 from MV\n" +
                    "JG is +309,+77 from MVDHQJ\n" +
                    "PCRNHH is between WBHN and GK\n" +
                    "WNF is -58,-42 from FNVPB\n" +
                    "TW is -16,-79 from HFCJVD\n" +
                    "Q is +161,+143 from TNFPQ\n" +
                    "FF is at 14968,17248\n" +
                    "RHHRSP is -193,-252 from MTTBKP\n" +
                    "NTHTK is -163,-68 from FF\n" +
                    "RKJKSR is -53,+144 from NCTKW\n" +
                    "QQFK is between TNFPQ and CQFBVF\n" +
                    "JJH is between MQCH and GP\n" +
                    "FGKP is between SVGP and FNVPB\n" +
                    "DSBG is -273,-167 from DGN\n" +
                    "VDDHQF is between T and GKTKD\n" +
                    "DCPS is between BBSWP and FKK\n" +
                    "HMP is at 10028,16655\n" +
                    "TSB is -217,-239 from KVBQ\n" +
                    "PP is -6,-24 from MCVFB\n" +
                    "QCDJK is between RQB and RWMNVJ\n" +
                    "VRFQCD is -114,-221 from HH\n" +
                    "QB is at 10924,16352\n" +
                    "HH is between VG and PRJWH\n" +
                    "SRT is at 14970,17299\n" +
                    "KPVH is +95,-202 from MFNQ\n" +
                    "V is at 15448,18709\n" +
                    "JBQWPG is -195,+109 from FMH\n" +
                    "PS is between RH and FBKJKH\n" +
                    "MSVNN is +246,+231 from RFDR\n" +
                    "HPJH is between RBP and GKGH\n" +
                    "DHHWT is between JJQCMH and VSG\n" +
                    "WTBDHG is at 10048,16911\n" +
                    "DSFKN is +8,-265 from TFNKHQ\n" +
                    "VTNQKB is -181,-107 from CCQGHB\n" +
                    "SDTFT is at 15776,17854\n" +
                    "VMQNV is +103,+9 from QMFC\n" +
                    "KPTVB is +376,-14 from K\n" +
                    "PRPBKR is between NQTK and GFDHF\n" +
                    "RM is +162,-181 from R\n" +
                    "RFDR is between DVDKT and BNJ\n" +
                    "JTBPM is between RFJKSM and NBFF\n" +
                    "CFMT is -6,+121 from WFHKVT\n" +
                    "MQHB is at 15185,18917\n" +
                    "NBQMB is +106,+118 from PFKTW\n" +
                    "PFKTW is between FKQNJH and VRQK\n" +
                    "VJH is between JG and GDVQ\n" +
                    "VGSW is between GV and HB\n" +
                    "TBP is between SHGJCJ and CQN\n" +
                    "DVBHT is -15,+145 from F\n" +
                    "FGKP is at 10360,17075\n" +
                    "KNHNRP is between QSVH and WG\n" +
                    "CM is between FPQJRP and BWD\n" +
                    "NSMC is between FQHN and MBFG\n" +
                    "WVJP is between WWCPK and CTR\n" +
                    "THJP is -208,+182 from NKH\n" +
                    "RFTP is +97,+101 from WPCJ\n" +
                    "CQN is between WFHKVT and SRJSPF\n" +
                    "NCBHMK is between CCSKBG and NSK\n" +
                    "RSS is between BG and HHVCKC\n" +
                    "RFTP is at 10279,17785\n" +
                    "GNW is between NFWHMK and QKDTD\n" +
                    "WHMBV is between WNCJT and FQMT\n" +
                    "NN is between NS and KJDBHN\n" +
                    "KGNH is +59,+67 from MC\n" +
                    "DHJ is at 10135,16768\n" +
                    "SCPVB is between JFTQS and WM\n" +
                    "SKNW is +156,-273 from VWWRVN\n" +
                    "MWDJ is between RWMBQR and HK\n" +
                    "NHHM is between NR and KJK\n" +
                    "THM is -167,+263 from MGS\n" +
                    "NTP is between RMBH and THHCVK\n" +
                    "X is -206,-57 from QGKM\n" +
                    "CKCK is -31,-92 from NB\n" +
                    "MV is at 11804,17819\n" +
                    "MTDCK is between NBFF and WGRT\n" +
                    "PCRNHH is at 9925,18793\n" +
                    "HN is between WNDHQ and SF\n" +
                    "BBC is +351,-269 from DTFSQM\n" +
                    "NPJSH is at 10552,16675\n" +
                    "VGNVT is at 10694,16322\n" +
                    "JPBN is between NFKNPQ and RHQSS\n" +
                    "DVGKBH is between WNCTC and VR\n" +
                    "PMM is between PCTBS and JTKS\n" +
                    "DGVCDT is between BKPB and GTKQ\n" +
                    "DNTGM is +2,-24 from DFVWN\n" +
                    "RSS is between HHVCKC and SM\n" +
                    "JD is between MW and PTMSGH\n" +
                    "NSK is -104,+261 from NF\n" +
                    "VFHH is between DSQ and KND\n" +
                    "DSQ is between RWJJSD and DWP\n" +
                    "VMBNTR is +84,-23 from DGGQD\n" +
                    "FMQS is +162,+70 from CF\n" +
                    "QRF is at 11264,17068\n" +
                    "RHBKCN is +206,-132 from VMGBRR\n" +
                    "QMBVF is between MH and WRFRF\n" +
                    "SRJSPF is +6,-121 from KJWMTH\n" +
                    "JDNPQR is at 10117,17133\n" +
                    "FHK is +22,-128 from GVRJPF\n" +
                    "PNKNBS is +31,-250 from VHVNJ\n" +
                    "NTVBQB is +188,-227 from FWF\n" +
                    "FGTVK is -139,-69 from QFGPNJ\n" +
                    "FVCV is between SNRF and SF\n" +
                    "TV is +111,-109 from BFFPW\n" +
                    "NGTN is -19,+76 from NMQJTC\n" +
                    "SVGP is +274,+153 from WVTBV\n" +
                    "WQ is between TBT and GWJ\n" +
                    "FGJWJN is +228,-176 from PQ\n" +
                    "FPVH is at 10414,17465\n" +
                    "WM is between NGMBQ and RCKFHN\n" +
                    "RDB is at 10500,17446\n" +
                    "HHCS is +145,-270 from KRV\n" +
                    "BD is at 14790,18179\n" +
                    "BQSS is -104,+261 from NF\n" +
                    "BTJTWH is -177,+133 from TMFRG\n" +
                    "C is -217,+218 from KS\n" +
                    "RS is at 15226,18164\n" +
                    "RD is between FPVH and QJH\n" +
                    "QFBBKH is +315,-70 from FFJC\n" +
                    "JDK is -188,+227 from BMVVSN\n" +
                    "DTFSQM is between QT and BQTK\n" +
                    "WWWF is between STQGTT and DCPS\n" +
                    "KPVH is +59,-18 from VWGPCM\n" +
                    "KKS is -191,-181 from DMWVMT\n" +
                    "QQNCGT is +62,+225 from HWC\n" +
                    "DGVCDT is between GTKQ and JTT\n" +
                    "FMDTC is between VNQQ and GN\n" +
                    "VTH is +305,+303 from BQMR\n" +
                    "WWGHBT is -103,-9 from KTSN\n" +
                    "JSM is between RWMNVJ and RQB\n" +
                    "RKKWV is +59,+67 from MC\n" +
                    "TDCVDV is between QFNJG and JSJ\n" +
                    "KTGWK is between PS and HWMB\n" +
                    "JM is +141,+16 from WGP\n" +
                    "BQK is at 9690,17943\n" +
                    "TKGCGD is between TFGCF and PNDGS\n" +
                    "BTJTWH is +228,-176 from PQ\n" +
                    "BC is at 14667,18384\n" +
                    "NNB is +117,-15 from FGS\n" +
                    "GCF is between KMVHFQ and HMBKFV\n" +
                    "MTT is between GNW and QJQRJN\n" +
                    "TWDQP is +31,+32 from RBJF\n" +
                    "MMH is +4,+251 from KWDF\n" +
                    "PKS is between WQPJ and SNJ\n" +
                    "JRDR is -21,+151 from GBGFV\n" +
                    "HWND is between WFCF and GDC\n" +
                    "WMNRGC is +342,-41 from DGN\n" +
                    "GWN is at 14750,18224\n" +
                    "TQMNHM is +31,+81 from RHBKCN\n" +
                    "GBJQJS is -149,-27 from MBKMCB\n" +
                    "SHQ is between QKNH and FVPB\n" +
                    "KHJV is between MBC and PM\n" +
                    "HQNTVR is -260,-52 from HSVQQ\n" +
                    "RHQSS is at 10690,17410\n" +
                    "HVPH is between RDVBS and VC\n" +
                    "PPJR is between HRTRV and KFRTN\n" +
                    "FFMWG is +238,+23 from FJMNSN\n" +
                    "RCP is between SMWCWB and HQ\n" +
                    "NFWHMK is +230,+100 from VNQG\n" +
                    "NQSFR is between TJK and HVH\n" +
                    "HR is -33,+331 from MQD\n" +
                    "NMQJTC is at 15361,17881\n" +
                    "BBSWP is +159,-135 from BDD\n" +
                    "RQGD is between HPN and GR\n" +
                    "MJVM is +115,-201 from CD\n" +
                    "PHNGSN is +51,-78 from BC\n" +
                    "MJ is -61,-2 from S\n" +
                    "TT is between CVP and DRQTCP\n" +
                    "RMFK is between WKD and TRPB\n" +
                    "WSBRHK is between FP and FBWNKS\n" +
                    "MWDJ is between RWMBQR and KJWFN\n" +
                    "GS is at 10517,17130\n" +
                    "RMFK is between JHDP and WKD\n" +
                    "FHB is -187,-47 from FBWNKS\n" +
                    "FVKG is -86,-29 from KD\n" +
                    "JPBN is between THM and JBQWR\n" +
                    "SHQ is between FVPB and MSDBRQ\n" +
                    "VTHB is between DGKBVT and BVSDDK\n" +
                    "QTJ is between VRP and QMHNBN\n" +
                    "VGSW is between HB and P\n" +
                    "DRQTCP is between VHNWJ and DQHB\n" +
                    "QFFD is between DNMQP and FSS\n" +
                    "NSMC is -78,+228 from VWN\n" +
                    "QDRS is -4,-190 from RV\n" +
                    "GBJQJS is -149,-27 from TR\n" +
                    "PBSQF is between CRS and QF\n" +
                    "TBSC is +260,+145 from TQRJ\n" +
                    "RWN is between VMQNV and KTSN\n" +
                    "TGBT is +185,-113 from FWJDQ\n" +
                    "TMSSBQ is -269,+152 from JTBNK\n" +
                    "PS is -34,-126 from NWR\n" +
                    "RHBKCN is -282,+1 from WC\n" +
                    "NT is -88,-318 from BFB\n" +
                    "RKR is +147,+79 from FC\n" +
                    "KMR is between DW and QK\n" +
                    "VRQK is at 14593,18391\n" +
                    "NCQ is -149,+155 from CGBF\n" +
                    "FBKJKH is +108,-42 from MPGGCW\n" +
                    "BQD is -109,-158 from PGQ\n" +
                    "BRS is between DHHWT and FJQMB\n" +
                    "PWBCW is +9,-119 from CGTK\n" +
                    "S is +151,-86 from NTV\n" +
                    "HD is +149,-342 from NQSFR\n" +
                    "MJSTW is -213,+364 from BTD\n" +
                    "MKH is between TKKFVC and HC\n" +
                    "BP is between SMWCWB and HQ\n" +
                    "HRR is at 10855,16742\n" +
                    "JVDGCN is +184,-173 from PVPH\n" +
                    "WDSQWM is at 15292,18345\n" +
                    "DVGKBH is between QF and CRS\n" +
                    "MQCH is -177,+133 from TMFRG\n" +
                    "BVTP is between BHT and NFRGV\n" +
                    "HWC is between HJFTRD and HWSMN\n" +
                    "MMMK is +57,-316 from WTBDHG\n" +
                    "JP is between KVPRQT and WQBT\n" +
                    "MP is +54,+159 from VJDTP\n" +
                    "KWMGG is between WWWF and KVHMGP\n" +
                    "BGRCB is between WDS and QGBCH\n" +
                    "FK is between BV and BDNHV\n" +
                    "WJDFS is +385,+99 from KGNH\n" +
                    "TGQ is between GMGBP and RTD\n" +
                    "QFBBKH is between MSTDH and KKS\n" +
                    "RKBVNN is at 11151,16202\n" +
                    "PCB is -274,-153 from FNVPB\n" +
                    "RNM is at 14639,18983\n" +
                    "JCTPJP is +252,-82 from GJBC\n" +
                    "VGHF is between RMFW and WKHJ\n" +
                    "NHDC is -3,+28 from CP\n" +
                    "HVPH is between FFJC and BVDKDK\n" +
                    "CMCSG is at 10083,16736\n" +
                    "KGF is between VMBD and SNRF\n" +
                    "BVSDDK is between GFSC and RV\n" +
                    "FJJ is +17,+124 from CSTMDP\n" +
                    "MMH is between BCDWCW and DVKS\n" +
                    "RBP is +27,-11 from RBPMHF\n" +
                    "TR is -210,+43 from VSV\n" +
                    "HSHQ is between JSDQCF and KP\n" +
                    "RJKCRJ is between MPNVHQ and VCH\n" +
                    "PWTGS is at 15378,17694\n" +
                    "MMCQ is between PMM and WKGW\n" +
                    "WTMV is between WBHN and GK\n" +
                    "PBG is +45,+68 from QTCPV\n" +
                    "CBQ is between QCT and VGNVT\n" +
                    "HHBW is at 9762,17019\n" +
                    "WMNRGC is +69,-330 from RTD\n" +
                    "BQMR is at 14187,18167\n" +
                    "TFGCF is between PV and V\n" +
                    "HWW is -183,+72 from VRWK\n" +
                    "FCWB is between NSPHCC and BTT\n" +
                    "HVH is between RNM and WNVN\n" +
                    "BQJVWG is -77,-106 from TBT\n" +
                    "SCDQQ is +159,+29 from SVSKNB\n" +
                    "RDN is at 15030,18271\n" +
                    "HSHQ is -44,+199 from PTRVDG\n" +
                    "SDD is at 9890,17221\n" +
                    "NDWG is between WNCTC and VR\n" +
                    "RQVHTJ is +70,+197 from KP\n" +
                    "VRFQCD is between VFTN and KP\n" +
                    "KB is +117,-15 from FGS\n" +
                    "JWWN is between DGKBVT and BVSDDK\n" +
                    "NTSPFR is between DKGCQT and DKSJ\n" +
                    "MTT is between GKTKD and T\n" +
                    "NRG is -433,-14 from CMQBCJ\n" +
                    "TWPFDQ is -24,-205 from HHCS\n" +
                    "DSDPWW is between HKVP and CTQTWN\n" +
                    "FP is between WVTBV and PCB\n" +
                    "N is between QWB and TKGCGD\n" +
                    "WH is -157,-17 from NP\n" +
                    "TK is -5,+9 from QJC\n" +
                    "VGB is between STQGTT and DCPS\n" +
                    "VRJ is between MBFG and FQHN\n" +
                    "JD is between PTMSGH and BJWJ\n" +
                    "GB is between NSCG and RBHDV\n" +
                    "RMDJ is -115,+201 from JS\n" +
                    "FBTBD is +77,-41 from NCCG\n" +
                    "JJQCMH is +90,-210 from SDHJHQ\n" +
                    "BVSN is +48,+41 from CVP\n" +
                    "KD is between QSSG and W\n" +
                    "JP is between KVPRQT and SBBBH\n" +
                    "WJQTR is between QTHC and VDS\n" +
                    "FWTBP is between SMGDB and GNT\n" +
                    "QKNH is +279,+329 from JDNPQR\n" +
                    "MJRVBQ is between NSWTM and D\n" +
                    "JTKS is between CGG and MJRRK\n" +
                    "GSPKJ is +132,+41 from PWBCW\n" +
                    "VWP is between WWTR and RMG\n" +
                    "SPCKF is -188,-112 from BWMSHC\n" +
                    "QFNJG is +307,-54 from CHWPN\n" +
                    "F is between H and SKNW\n" +
                    "DQ is +88,+318 from MPWR\n" +
                    "VMTTR is at 9659,17928\n" +
                    "HJTK is between VHGM and VV\n" +
                    "M is -106,-328 from TQN\n" +
                    "NFFR is -183,-227 from DVBHT\n" +
                    "QWB is between HFVJ and WDSQWM\n" +
                    "TWPFDQ is at 10990,16882\n" +
                    "JRJRC is at 9821,16683\n" +
                    "SHMC is +225,+26 from VC\n" +
                    "CM is between BWD and GVP\n" +
                    "RJQGN is -352,+131 from MBSC\n" +
                    "WHFR is +79,+75 from KPSMGT\n" +
                    "FGRRH is between HDTTRG and WTJG\n" +
                    "SKCHQQ is at 9747,17710\n" +
                    "BVSN is between MMFMQB and GKJM\n" +
                    "CBC is +260,+145 from TQRJ\n" +
                    "MTQMF is +60,-205 from SKNW\n" +
                    "PKS is +109,-78 from VRJ\n" +
                    "SBMHW is -232,+78 from GFHKMT\n" +
                    "QRF is between WNKWT and NKGMMP\n" +
                    "NMPFK is at 10120,18394\n" +
                    "KM is at 10575,16974\n" +
                    "PQDHRN is +122,-205 from RQGD\n" +
                    "BG is +227,+51 from JTT\n" +
                    "JQVJG is at 14865,18801\n" +
                    "BCDWCW is between BQJVWG and JMKMF\n" +
                    "BDG is between PPMS and CP\n" +
                    "TDBPPQ is +95,-202 from MFNQ\n" +
                    "RPNVCP is between G and RKCN\n" +
                    "RBJF is -111,+79 from QSVH\n" +
                    "FP is -186,-147 from FGVK\n" +
                    "QMBVF is -31,+58 from RGVMMF\n" +
                    "KKK is -111,+109 from SPNVSG\n" +
                    "TBG is +191,+146 from WCWFG\n" +
                    "TP is between BJWJ and BFFGFH\n" +
                    "HSKJB is -114,+16 from JGP\n" +
                    "MJDR is between CVWV and DT\n" +
                    "PB is between GR and VRP\n" +
                    "TSPNC is between KKK and BFFPW\n" +
                    "VJH is between GDVQ and THSJ\n" +
                    "SGPJPV is +137,+168 from JQHSR\n" +
                    "MCDKVS is between PTJNMJ and HRKH\n" +
                    "QFWSMN is between SSMQN and BD\n" +
                    "DMFTSB is between SCDQQ and GG\n" +
                    "FWFKWW is between VCCN and PHVM\n" +
                    "TWP is at 14897,18569\n" +
                    "JBMQ is at 14939,18008\n" +
                    "JWWN is between WRWG and MBRCRP";

    public static void main(String[] args) {
        Util.time(() -> a(Input.parse(TEST_INPUT)));
        Util.time(() -> a(Input.parse(INPUT)));
        Util.time(() -> b(Input.parse(INPUT)));
    }
}

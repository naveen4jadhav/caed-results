# BME701 – Finite Element Methods · Module 1

VTU 2022 scheme, 7th-semester Mechanical Engineering.
Lecture deck by Prof. Naveen J, Dept. of Mechanical Engineering,
Government Engineering College, Raichur.

## Contents

| File | Description |
|---|---|
| `BME701_Module1_FEM.pptx` | Final 55-slide PowerPoint deck (16:9, Times New Roman, ~3 MB). |
| `build_deck.js` | pptxgenjs script that builds the deck from the assets in this folder. |
| `gen_figs.py` | matplotlib script that generates the 18 figures in `figs/`. |
| `figs/` | 18 PNG figures used by the deck (200 dpi, serif labels). |
| `logo_vtu.png`, `logo_gec.png` | University and college logos. |

## Rebuild locally

```bash
python3 gen_figs.py             # regenerates figs/*.png
npm install pptxgenjs           # only if not already installed
node   build_deck.js            # writes BME701_Module1_FEM.pptx
```

## Slide plan

| Slides | Topic |
|---|---|
| 1 | Title slide (VTU / GEC / BME701) |
| 2–3 | Syllabus and learning objectives |
| 4–8 | Introduction to FEM, general steps flowchart |
| 9–12 | Engineering applications, pros & cons |
| 13–19 | Discretization, element types, connectivity, half-bandwidth, resequencing |
| 20–23 | Stiffness (spring analogy, bar k = AE/L, flexibility, BCs) |
| 24–33 | Elasticity: loads, stress, strain, 1-D/2-D/3-D relations, plane stress vs plane strain, Poisson, Lamé |
| 34–40 | Deriving element [k]: shape functions, B, potential-energy, k = (AE/L)[1 −1; −1 1], properties |
| 41–45 | Assembly of global K and F (worked 3-node example), system KQ = F |
| 46–51 | Elimination method, penalty method, worked numericals, comparison table |
| 52–55 | Mind map, likely VTU exam questions, formula sheet, references |

## References

Logan · Chandrupatla & Belegundu · S. S. Rao · P. Seshu · VTU BME701 syllabus.

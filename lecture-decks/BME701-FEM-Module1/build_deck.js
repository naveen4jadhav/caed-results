// Build BME701 – Finite Element Methods, Module 1 lecture deck.
// Style: reproduces VTU reference deck (Times New Roman throughout, VTU + GEC logos,
// navy titles, maroon accents). 16:9 widescreen per master prompt.

const path = require('path');
const fs   = require('fs');
const pptxgen = require('pptxgenjs');

const FIG = path.join(__dirname, 'figs');
const OUT = path.join(__dirname, 'BME701_Module1_FEM.pptx');

const pres = new pptxgen();
pres.layout   = 'LAYOUT_WIDE';   // 13.333 x 7.5 in
pres.title    = 'BME701 – Finite Element Methods, Module 1';
pres.author   = 'Prof. Naveen J, GEC Raichur';
pres.subject  = 'FEM Module 1 lecture deck (VTU 2022 Scheme)';
pres.company  = 'Government Engineering College, Raichur';

const SW = 13.333, SH = 7.5;

// ---------- palette (from reference deck) ----------
const NAVY   = '1F4E79';
const MAROON = '961414';
const PURPLE = '5A3C96';
const MEDBL  = '3469A8';
const LIGHT  = 'D6E8F5';
const CREAM  = 'FFF7DC';
const GREY   = '555555';
const BLACK  = '000000';
const WHITE  = 'FFFFFF';
const BOX    = 'E9F1F9';

const FONT = 'Times New Roman';

// ---------- reusable helpers ----------
let SLIDE_N = 0;

function addFooter(slide, extra) {
  slide.addText(
    [{ text: `BME701 – FEM  |  Module 1  |  Slide ${SLIDE_N}`, options: {} }],
    {
      x: 8.7, y: 7.15, w: 4.4, h: 0.3,
      fontFace: FONT, fontSize: 11, color: GREY,
      align: 'right', margin: 0,
    }
  );
  slide.addText(
    'Prof. Naveen J  ·  GEC Raichur',
    {
      x: 0.3, y: 7.15, w: 5.5, h: 0.3,
      fontFace: FONT, fontSize: 11, color: GREY,
      align: 'left', margin: 0,
    }
  );
  // slim navy divider under title area
  slide.addShape(pres.ShapeType.line, {
    x: 0.4, y: 1.15, w: 12.5, h: 0,
    line: { color: NAVY, width: 1.25 },
  });
  if (extra && extra.examTag) {
    slide.addShape(pres.ShapeType.roundRect, {
      x: 11.35, y: 0.28, w: 1.75, h: 0.42,
      fill: { color: MAROON }, line: { color: MAROON },
      rectRadius: 0.08,
    });
    slide.addText('VTU Exam Important', {
      x: 11.35, y: 0.28, w: 1.75, h: 0.42,
      fontFace: FONT, fontSize: 11, bold: true, italic: true,
      color: WHITE, align: 'center', valign: 'middle', margin: 0,
    });
  }
}

function contentSlide(titleText, examTag = false) {
  SLIDE_N += 1;
  const s = pres.addSlide();
  s.background = { color: WHITE };
  s.addText(titleText, {
    x: 0.4, y: 0.32, w: 10.8, h: 0.75,
    fontFace: FONT, fontSize: 32, bold: true, color: NAVY,
    align: 'left', valign: 'middle', margin: 0,
  });
  addFooter(s, { examTag });
  return s;
}

function bullets(slide, items, opts = {}) {
  // items: array of strings or {text, bold, indent}
  const paras = items.map((it, i) => {
    let t = typeof it === 'string' ? it : it.text;
    const bold = typeof it === 'object' && it.bold;
    const indent = typeof it === 'object' && it.indent ? it.indent : 0;
    return {
      text: t,
      options: {
        bullet: { code: '25AA' },
        paraSpaceAfter: 6,
        breakLine: i < items.length - 1,
        bold: !!bold,
        indentLevel: indent,
      },
    };
  });
  slide.addText(paras, Object.assign({
    x: 0.5, y: 1.35, w: 12.4, h: 5.5,
    fontFace: FONT, fontSize: 22, color: BLACK,
    align: 'left', valign: 'top',
    paraSpaceAfter: 6,
  }, opts));
}

function boxedFormula(slide, x, y, w, h, tex, opts = {}) {
  slide.addShape(pres.ShapeType.roundRect, {
    x, y, w, h,
    fill: { color: opts.fill || CREAM },
    line: { color: opts.border || MAROON, width: 1.6 },
    rectRadius: 0.08,
  });
  slide.addText(tex, {
    x, y, w, h,
    fontFace: FONT, fontSize: opts.size || 24, bold: true,
    color: opts.color || MAROON, align: 'center', valign: 'middle',
    margin: 0,
  });
}

function keyPoint(slide, x, y, w, h, title, body) {
  slide.addShape(pres.ShapeType.roundRect, {
    x, y, w, h, fill: { color: BOX },
    line: { color: NAVY, width: 1.2 }, rectRadius: 0.08,
  });
  slide.addText(
    [
      { text: title,
        options: { bold: true, color: NAVY, fontSize: 18, breakLine: true } },
      { text: body,
        options: { color: BLACK, fontSize: 16 } },
    ],
    { x: x + 0.15, y: y + 0.1, w: w - 0.3, h: h - 0.2,
      fontFace: FONT, valign: 'top', margin: 0 }
  );
}

function twoColumn(slide, leftBullets, rightImage, opts = {}) {
  bullets(slide, leftBullets, {
    x: 0.5, y: 1.4, w: 6.4, h: 5.4,
    fontFace: FONT, fontSize: opts.leftSize || 20,
  });
  slide.addImage({
    path: rightImage,
    x: 7.1, y: 1.4, w: 5.9, h: opts.imgH || 4.9,
  });
  if (opts.caption) {
    slide.addText(opts.caption, {
      x: 7.1, y: 1.4 + (opts.imgH || 4.9) + 0.03, w: 5.9, h: 0.35,
      fontFace: FONT, fontSize: 14, italic: true, color: NAVY, align: 'center',
      margin: 0,
    });
  }
}

function figureCaption(slide, x, y, w, txt) {
  slide.addText(txt, {
    x, y, w, h: 0.35,
    fontFace: FONT, fontSize: 14, italic: true, color: NAVY, align: 'center',
    margin: 0,
  });
}

// ================================================================
// TITLE SLIDE (slide 1) — mirrors reference deck layout
// ================================================================
function slide_title() {
  SLIDE_N = 1;
  const s = pres.addSlide();
  // subtle top-down gradient background using layered rectangles
  s.addShape(pres.ShapeType.rect, {
    x: 0, y: 0, w: SW, h: SH,
    fill: { color: LIGHT }, line: { color: LIGHT },
  });
  s.addShape(pres.ShapeType.rect, {
    x: 0, y: 3.0, w: SW, h: 4.5,
    fill: { color: WHITE, transparency: 20 }, line: { color: WHITE, transparency: 100 },
  });

  // logos, centered top
  s.addImage({ path: path.join(__dirname, 'logo_vtu.png'), x: 5.7, y: 0.25, w: 1.05, h: 0.95 });
  s.addImage({ path: path.join(__dirname, 'logo_gec.png'), x: 6.9, y: 0.25, w: 1.05, h: 0.95 });

  // header text stack
  const H = (t, y, sz, col, bold = true) =>
    s.addText(t, { x: 0.5, y, w: 12.3, h: 0.45,
      fontFace: FONT, fontSize: sz, bold, color: col, align: 'center', margin: 0 });

  H('VISVESVARAYA TECHNOLOGICAL UNIVERSITY', 1.35, 26, BLACK);
  H('BELAGAVI, KARNATAKA – 590018',           1.80, 20, BLACK);
  H('LECTURE PRESENTATION',                   2.30, 18, MAROON);
  H('SEVENTH SEMESTER  ·  2022 SCHEME',       2.70, 16, PURPLE);

  // Course title big block
  s.addShape(pres.ShapeType.roundRect, {
    x: 1.0, y: 3.25, w: 11.3, h: 1.35,
    fill: { color: NAVY }, line: { color: NAVY }, rectRadius: 0.12,
  });
  s.addText([
    { text: 'BME701 – FINITE ELEMENT METHODS\n', options: { bold: true, fontSize: 30, color: WHITE, breakLine: true } },
    { text: 'MODULE 1 : Introduction & Principles of Elasticity',
      options: { bold: true, italic: true, fontSize: 22, color: LIGHT } },
  ], {
    x: 1.0, y: 3.25, w: 11.3, h: 1.35,
    fontFace: FONT, align: 'center', valign: 'middle', margin: 0,
  });

  // Guide info
  s.addText('PRESENTED BY', {
    x: 0.5, y: 5.05, w: 12.3, h: 0.35,
    fontFace: FONT, fontSize: 15, bold: true, color: MEDBL, align: 'center', margin: 0,
  });
  s.addShape(pres.ShapeType.roundRect, {
    x: 3.4, y: 5.45, w: 6.5, h: 0.95,
    fill: { color: WHITE }, line: { color: NAVY, width: 1.4 }, rectRadius: 0.08,
  });
  s.addText([
    { text: 'Prof. NAVEEN J\n', options: { bold: true, fontSize: 22, color: MAROON, breakLine: true } },
    { text: 'Department of Mechanical Engineering',
      options: { fontSize: 15, color: BLACK } },
  ], { x: 3.4, y: 5.45, w: 6.5, h: 0.95, fontFace: FONT, align: 'center', valign: 'middle', margin: 0 });

  s.addText('GOVERNMENT ENGINEERING COLLEGE, RAICHUR – 584135', {
    x: 0.5, y: 6.55, w: 12.3, h: 0.35,
    fontFace: FONT, fontSize: 15, bold: true, color: BLACK, align: 'center', margin: 0,
  });
  s.addText('Academic Year 2025-26', {
    x: 0.5, y: 6.90, w: 12.3, h: 0.35,
    fontFace: FONT, fontSize: 13, bold: true, color: MEDBL, align: 'center', margin: 0,
  });

  s.addNotes(
    'Welcome the class to the first lecture of the Finite Element Methods course. ' +
    'Introduce yourself briefly. Explain that this is Module 1 of five modules in the VTU 2022 scheme, ' +
    'and that this module lays the entire foundation of FEM. Tell students that by the end of the module ' +
    'they should be able to explain what FEM is, discretize a simple bar, derive its stiffness matrix, ' +
    'assemble the global system, and apply boundary conditions using both elimination and penalty methods.'
  );
}

// ================================================================
// Slide 2 — Module 1 syllabus (VTU)
// ================================================================
function slide_syllabus() {
  const s = contentSlide('Module 1 – Syllabus (as printed by VTU)');
  s.addShape(pres.ShapeType.roundRect, {
    x: 0.5, y: 1.35, w: 12.4, h: 5.5,
    fill: { color: BOX }, line: { color: NAVY, width: 1.3 }, rectRadius: 0.1,
  });
  const items = [
    'General description of the Finite Element Method (FEM); engineering applications of FEA.',
    'Discretization : node numbering, node and element connectivity, node/element resequencing.',
    'Concept of stiffness; boundary conditions.',
    'Principles of Elasticity : strain–displacement and stress–strain relations for 1-D, 2-D and 3-D cases.',
    'Derivation of the elemental stiffness matrix; properties of the stiffness matrix.',
    'Assembly of the global stiffness matrix and load vector.',
    'Handling of boundary conditions : elimination method and penalty method.',
  ];
  const paras = items.map((t, i) => ({
    text: `${i + 1}.  ${t}`,
    options: { breakLine: i < items.length - 1, paraSpaceAfter: 12 },
  }));
  s.addText(paras, {
    x: 0.85, y: 1.55, w: 11.7, h: 5.1,
    fontFace: FONT, fontSize: 20, color: BLACK, valign: 'top', margin: 0,
  });
  s.addNotes(
    'This is the exact syllabus wording published by VTU for BME701 Module 1. ' +
    'Read each point once; tell students where in the module each topic will appear. ' +
    'Point 1 is our starting concept, points 2–3 give the language of FEM, point 4 is the physics from mechanics of solids, and points 5–7 do the actual math and matrix work. ' +
    'Every exam question on Module 1 will be traceable to one of these seven lines.'
  );
}

// ================================================================
// Slide 3 — Course outcomes / learning objectives
// ================================================================
function slide_outcomes() {
  const s = contentSlide('Learning Objectives  &  Course Outcomes');
  s.addText('At the end of Module 1 the student will be able to :', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.4,
    fontFace: FONT, fontSize: 20, italic: true, color: NAVY, margin: 0,
  });
  const cos = [
    ['CO1.1', 'Explain the basic idea of FEM and list its engineering applications.'],
    ['CO1.2', 'Discretize a 1-D domain, number nodes / elements and prepare a connectivity table.'],
    ['CO1.3', 'Write strain–displacement and stress–strain relations for 1-D, 2-D and 3-D cases.'],
    ['CO1.4', 'Derive the stiffness matrix of a bar element and list its properties.'],
    ['CO1.5', 'Assemble global K and F for a multi-element bar and apply essential BCs by the elimination and penalty methods.'],
  ];
  const rows = [[{ text: 'CO',   options: { bold: true, color: WHITE, fill: { color: NAVY }, valign: 'middle', align: 'center' } },
                 { text: 'Statement', options: { bold: true, color: WHITE, fill: { color: NAVY }, valign: 'middle', align: 'center' } }]];
  cos.forEach(([c, t]) => rows.push([
    { text: c, options: { bold: true, color: MAROON, valign: 'middle', align: 'center' } },
    { text: t, options: { color: BLACK, valign: 'middle', align: 'left' } },
  ]));
  s.addTable(rows, {
    x: 0.5, y: 1.9, w: 12.4,
    colW: [1.4, 11.0],
    fontFace: FONT, fontSize: 18,
    border: { pt: 0.75, color: NAVY },
    autoPage: false,
  });
  s.addNotes(
    'Every VTU rubric maps to one of these outcomes. Make it explicit that CO1.5 is the highest-scoring one — ' +
    'it always shows up as a 10-mark numerical. Encourage students to tick each outcome as we cover it.'
  );
}

// ================================================================
// Slide 4 — What is FEM
// ================================================================
function slide_what_is_fem() {
  const s = contentSlide('What is the Finite Element Method ?');
  bullets(s, [
    'FEM is a numerical technique to solve engineering problems governed by differential equations.',
    'The continuous body is divided (discretized) into small pieces called finite elements.',
    'Each element is described by a simple equation; elements share common points called nodes.',
    'The element equations are assembled into a global system  K Q = F  and solved on a computer.',
    'Results (stress, strain, temperature, flow, …) are then obtained at every node and element.',
  ]);
  s.addShape(pres.ShapeType.roundRect, {
    x: 0.5, y: 6.05, w: 12.4, h: 0.85,
    fill: { color: CREAM }, line: { color: MAROON, width: 1.3 }, rectRadius: 0.08,
  });
  s.addText('Key idea :  approximate a hard continuous problem by many small, easy problems.', {
    x: 0.5, y: 6.05, w: 12.4, h: 0.85,
    fontFace: FONT, fontSize: 20, bold: true, italic: true, color: MAROON,
    align: 'center', valign: 'middle', margin: 0,
  });
  s.addNotes(
    'Introduce the vocabulary — “continuum”, “discretization”, “nodes”, “elements” — but do not rely on it yet. ' +
    'Analogy : cutting a cake into slices to eat it. Each slice is small and easy; adding them back gives the whole cake. ' +
    'Say aloud that FEM turns calculus into algebra, and algebra is what the computer likes.'
  );
}

// ================================================================
// Slide 5 — Why we need FEM
// ================================================================
function slide_why_fem() {
  const s = contentSlide('Why do we need FEM ?');
  bullets(s, [
    'Real machines have complex shapes — brackets, crankshafts, blades, implants — with holes and fillets.',
    'Analytical (closed-form) formulas exist only for simple shapes : straight bar, circular shaft, thin plate.',
    'Materials are non-uniform (composites, steps in area) and loads may be complex (thermal + mechanical).',
    'Prototyping and physical testing are expensive and slow; a virtual FEM test takes minutes.',
    'FEM can handle any geometry, any load, any material — as long as we mesh it fine enough.',
  ]);
  keyPoint(s, 0.5, 6.05, 12.4, 0.85, 'Bottom line',
    'FEM lets an engineer analyze what an equation cannot solve by hand.');
  s.addNotes(
    'Ask students to imagine trying to hand-calculate stress in an automotive connecting rod : impossible with elasticity formulas alone. ' +
    'Emphasize that FEM is the everyday design tool in ANSYS, Abaqus, NASTRAN, SolidWorks Simulation, LS-DYNA. ' +
    'For biomedical engineers : implants, prosthetics, bone-scaffold analysis all use FEM.'
  );
}

// ================================================================
// Slide 6 — Analytical vs Numerical (comparison table)
// ================================================================
function slide_analytical_vs_numerical() {
  const s = contentSlide('Analytical  vs.  Numerical Methods');
  const rows = [
    [
      { text: 'Feature',         options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Analytical',      options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Numerical (FEM)', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Approach' }, { text: 'Closed-form mathematical solution' }, { text: 'Approximate solution using discretization' }],
    [{ text: 'Geometry handled' }, { text: 'Simple, regular shapes only' }, { text: 'Any complex 3-D shape' }],
    [{ text: 'Accuracy' }, { text: 'Exact, but only for idealized problem' }, { text: 'Approximate; improves with finer mesh' }],
    [{ text: 'Effort' }, { text: 'Pen-and-paper derivation' }, { text: 'Requires computer & software' }],
    [{ text: 'Example' }, { text: 'σ = P/A  for a uniform bar' }, { text: 'ANSYS analysis of a bracket' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4,
    colW: [2.5, 4.95, 4.95],
    fontFace: FONT, fontSize: 18, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle',
    autoPage: false,
  });
  s.addNotes(
    'Stress two things : (i) analytical is the gold standard for accuracy but limited in scope, (ii) FEM trades some accuracy for enormous flexibility. ' +
    'Ask : which method would you use to check the FEM answer for a straight bar? Answer : analytical σ = P/A. ' +
    'This is exactly how FEM software is validated during development.'
  );
}

// ================================================================
// Slide 7 — Basic idea : continuum → discretized (image)
// ================================================================
function slide_continuum() {
  const s = contentSlide('Basic Idea :  Divide the Body into Elements');
  s.addImage({ path: `${FIG}/fig02_bracket.png`, x: 0.6, y: 1.4, w: 8.3, h: 4.5 });
  figureCaption(s, 0.6, 5.95, 8.3, 'Fig. 1.2 — Continuum body vs. finite-element discretization');
  bullets(s, [
    'A continuous body has infinitely many points → infinite unknowns.',
    'After meshing, only a finite number of nodes carry unknowns.',
    'Displacement inside an element is interpolated from its nodes.',
    'Finer mesh → more accurate solution, but more computer time.',
  ], { x: 9.1, y: 1.4, w: 3.9, h: 5.5, fontSize: 17 });
  s.addNotes(
    'Point to the figure : the bracket on the left is a real continuous body; on the right the same bracket is meshed with many small elements. ' +
    'Every intersection of mesh lines is a node. Explain that “mesh” and “discretization” are used interchangeably. ' +
    'Warn about the trade-off : mesh too coarse → inaccurate; mesh too fine → very slow.'
  );
}

// ================================================================
// Slide 8 — General steps flowchart
// ================================================================
function slide_flowchart() {
  const s = contentSlide('General Steps of FEM');
  s.addImage({ path: `${FIG}/fig01_flowchart.png`, x: 0.6, y: 1.35, w: 12.1, h: 5.0 });
  figureCaption(s, 0.6, 6.4, 12.1, 'Fig. 1.1 — General steps of the Finite Element Method');
  s.addNotes(
    'Walk through the three phases : pre-processing (geometry, mesh, material, loads), solution (element K, assemble, solve KQ=F), post-processing (interpret results). ' +
    'Explain that in industry these three phases correspond to three different software tools or three tabs in ANSYS Workbench. ' +
    'Emphasize the yellow bar at the bottom : Physical Problem → Mathematical Model → FEM Approximation → Engineering Answer.'
  );
}

// ================================================================
// Slide 9 — Applications panel
// ================================================================
function slide_applications() {
  const s = contentSlide('Engineering Applications of FEA');
  s.addImage({ path: `${FIG}/fig03_applications.png`, x: 0.6, y: 1.35, w: 12.1, h: 5.0 });
  figureCaption(s, 0.6, 6.4, 12.1, 'Fig. 1.3 — Common engineering applications of FEA');
  s.addNotes(
    'Ask students to name industries that use each icon. Bring in aerospace (wing loads), automotive (crash), civil (dams, bridges), biomedical (bone/implant). ' +
    'The same FEM machinery — nodes, elements, K, F — is used for all of them; only the physics equation changes.'
  );
}

// ================================================================
// Slide 10 — Structural / Thermal / Fluid
// ================================================================
function slide_apps_domains() {
  const s = contentSlide('Application Domains — Structural, Thermal, Fluid');
  const rows = [
    [
      { text: 'Domain',    options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Unknown at each node', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Governing equation',   options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Typical result',       options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Structural / Stress' }, { text: 'Displacements u, v, w' },   { text: 'Equilibrium (elasticity)' }, { text: 'Stress, strain, deflection' }],
    [{ text: 'Heat transfer' },       { text: 'Temperature T' },           { text: 'Fourier’s law of conduction' }, { text: 'Temperature field, heat flux' }],
    [{ text: 'Fluid flow (CFD)' },    { text: 'Velocity u, v; pressure p'}, { text: 'Navier–Stokes equations' }, { text: 'Velocity, pressure contours' }],
    [{ text: 'Vibration / dynamics' },{ text: 'Displacements u(t)' },      { text: 'Newton’s second law (M ü + C u̇ + K u = F)' }, { text: 'Natural frequencies, mode shapes' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4,
    colW: [2.6, 2.9, 3.9, 3.0],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'Same solver, different physics. In every column the workflow is identical : mesh → element equation → assemble → apply BC → solve. ' +
    'Tell students the language of Module 1 (K, F, DOF, boundary condition) is the language they will use no matter which physics they eventually analyze.'
  );
}

// ================================================================
// Slide 11 — More applications
// ================================================================
function slide_apps_extra() {
  const s = contentSlide('Application Domains  (Contd.)');
  const cards = [
    ['Automotive', 'Crash simulation, chassis stiffness, engine mounts, NVH analysis of body-in-white.'],
    ['Aerospace',  'Wing bending, fuselage stress, composite lay-up, thermal shield of re-entry vehicles.'],
    ['Biomedical', 'Bone-implant interface, dental crown stress, cardiovascular stents, prosthetic joints.'],
    ['Civil / Structural', 'Bridges, high-rise buildings, dam analysis, seismic response of foundations.'],
    ['Manufacturing', 'Sheet-metal forming, forging, casting solidification, welding residual stress.'],
    ['Electromagnetics', 'Motor design, antenna radiation, PCB thermal analysis, MRI coil modelling.'],
  ];
  const gapX = 0.15, gapY = 0.20;
  const cardW = (12.4 - 2 * gapX) / 3;
  const cardH = (5.4 - gapY) / 2;
  cards.forEach((c, i) => {
    const r = Math.floor(i / 3), col = i % 3;
    const x = 0.5 + col * (cardW + gapX);
    const y = 1.4 + r * (cardH + gapY);
    s.addShape(pres.ShapeType.roundRect, {
      x, y, w: cardW, h: cardH,
      fill: { color: BOX }, line: { color: NAVY, width: 1.1 }, rectRadius: 0.09,
    });
    s.addText([
      { text: c[0], options: { bold: true, color: NAVY, fontSize: 20, breakLine: true } },
      { text: c[1], options: { color: BLACK, fontSize: 16 } },
    ], { x: x + 0.18, y: y + 0.15, w: cardW - 0.36, h: cardH - 0.3,
         fontFace: FONT, valign: 'top', margin: 0 });
  });
  s.addNotes(
    'Round-robin: ask each student to name a company or product using FEA in each domain. ' +
    'For BME701 (a Mechanical elective on FEM), highlight automotive/aerospace/biomedical since these are where recruiters look.'
  );
}

// ================================================================
// Slide 12 — Advantages & limitations
// ================================================================
function slide_pros_cons() {
  const s = contentSlide('Advantages  &  Limitations of FEM');
  const rows = [
    [
      { text: 'Advantages',  options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'Limitations', options: { bold: true, color: WHITE, fill: { color: MAROON }, align: 'center' } },
    ],
    [{ text: '• Handles any geometry — complex 3-D shapes, holes, fillets.' },
     { text: '• Only an approximate solution; accuracy depends on mesh.' }],
    [{ text: '• Handles any loading & boundary condition (mechanical + thermal + fluid).' },
     { text: '• Needs computer time and memory — large problems are costly.' }],
    [{ text: '• Handles any material — composites, anisotropic, non-linear.' },
     { text: '• Poor mesh gives wrong answers; results must be checked.' }],
    [{ text: '• Same code solves many physical problems.' },
     { text: '• Modelling errors (loads, BCs, material) can be hard to detect.' }],
    [{ text: '• Cheap “virtual prototype” — reduces need for physical tests.' },
     { text: '• Requires trained engineer to interpret results correctly.' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [6.2, 6.2],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'top', autoPage: false,
  });
  s.addNotes(
    'Emphasize the golden rule of FEM : “garbage in, garbage out”. A wrong material property, a wrong boundary condition, ' +
    'a badly-shaped element — any one of these will give a plausible-looking but wrong answer. ' +
    'Sanity check every FEM result against a hand calculation on a simplified version of the same geometry.'
  );
}

// ================================================================
// Slide 13 — Discretization concept
// ================================================================
function slide_discretization() {
  const s = contentSlide('Discretization — What Does It Mean ?');
  bullets(s, [
    'Discretization = dividing a continuous body into a finite number of elements.',
    'Each element is a small, simple region (line, triangle, quad, tet, brick).',
    'Elements are joined only at their nodes; nodes carry the unknown DOFs.',
    'Number of elements + node placement is chosen by the analyst → this is meshing.',
    'A good mesh is fine where stress changes rapidly and coarse where it is uniform.',
  ], { fontSize: 20, x: 0.5, y: 1.4, w: 6.5, h: 5.4 });
  s.addImage({ path: `${FIG}/fig02_bracket.png`, x: 7.1, y: 1.4, w: 5.9, h: 4.8 });
  figureCaption(s, 7.1, 6.25, 5.9, 'Fig. 1.2 — Continuum vs. discretized bracket');
  s.addNotes(
    'Analogy : cutting a cake into slices. Each slice (element) is easy to grab (analyze); adding them back gives the whole cake. ' +
    'Highlight that nodes are not physical objects — they are chosen points of the mathematical mesh.'
  );
}

// ================================================================
// Slide 14 — Element types
// ================================================================
function slide_element_types() {
  const s = contentSlide('Types of Elements  (1-D, 2-D, 3-D)');
  s.addImage({ path: `${FIG}/fig04_elements.png`, x: 0.5, y: 1.35, w: 8.0, h: 4.7 });
  figureCaption(s, 0.5, 6.1, 8.0, 'Fig. 1.4 — Common finite element shapes');
  const rows = [
    [{ text: 'Family',  options: { bold: true, color: WHITE, fill: { color: NAVY } } },
     { text: 'Element', options: { bold: true, color: WHITE, fill: { color: NAVY } } }],
    [{ text: '1-D' }, { text: 'Line (bar, beam, truss)' }],
    [{ text: '2-D' }, { text: 'Triangle, quadrilateral' }],
    [{ text: '3-D' }, { text: 'Tetrahedron, hexahedron, prism' }],
    [{ text: 'Axi-symmetric' }, { text: 'Ring elements' }],
    [{ text: 'Higher order' }, { text: 'Quadratic / cubic with mid-side nodes' }],
  ];
  s.addTable(rows, {
    x: 8.7, y: 1.4, w: 4.4, colW: [1.4, 3.0],
    fontFace: FONT, fontSize: 15, color: BLACK,
    border: { pt: 0.6, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'Choice of element is dictated by geometry and cost. A bar or truss uses 1-D line elements. Sheet-metal panels use 2-D shells. ' +
    'Bulky machine parts need 3-D tets or hexes. Mid-side nodes (higher-order) give more accuracy per element but cost more per DOF.'
  );
}

// ================================================================
// Slide 15 — Node numbering rules (stepped bar)
// ================================================================
function slide_stepped_bar() {
  const s = contentSlide('Node Numbering Rules  —  Stepped Bar Example');
  s.addImage({ path: `${FIG}/fig05_stepped_bar.png`, x: 0.6, y: 1.35, w: 12.1, h: 3.6 });
  figureCaption(s, 0.6, 4.95, 12.1, 'Fig. 1.5 — Stepped bar discretized into three 1-D elements');
  bullets(s, [
    'Number nodes along the load path — start from a support (node 1) and move outward.',
    'Elements are numbered in the same sequence, e.g., element (1) between nodes 1–2.',
    'Every node has a unique global number; every element has a unique global number.',
    'Well-ordered numbers minimize bandwidth of the global stiffness matrix (see Fig. 1.7).',
  ], { fontSize: 18, x: 0.6, y: 5.4, w: 12.1, h: 1.5 });
  s.addNotes(
    'Ask the class what would happen if node 3 were numbered as 7 in this bar. Answer : the K matrix would develop entries far off the diagonal, increasing storage and CPU time. ' +
    'Emphasize : numbering is a bookkeeping choice; the physics doesn’t care, the computer does.'
  );
}

// ================================================================
// Slide 16 — Local vs Global numbering
// ================================================================
function slide_local_global() {
  const s = contentSlide('Local  vs.  Global Node Numbering');
  s.addImage({ path: `${FIG}/fig06_local_global.png`, x: 0.5, y: 1.35, w: 8.3, h: 3.5 });
  figureCaption(s, 0.5, 4.85, 8.3, 'Fig. 1.6 — Local (1, 2) vs global (2, 3) numbering');
  keyPoint(s, 9.0, 1.4, 4.0, 5.0,
    'Two kinds of numbers',
    'LOCAL numbers 1 and 2 belong to the element and are used to write k = (AE/L)[1 −1;−1 1].  ' +
    'GLOBAL numbers identify the same nodes in the whole mesh; assembly maps local → global.'
  );
  s.addNotes(
    'This is the single biggest source of confusion for beginners. Every element derives its own k in local numbering (always 1 and 2). ' +
    'The connectivity table converts local into global. Draw the mapping arrow explicitly on the board.'
  );
}

// ================================================================
// Slide 17 — Connectivity table
// ================================================================
function slide_connectivity() {
  const s = contentSlide('Node and Element Connectivity');
  s.addText('Connectivity table for the stepped bar (Fig. 1.5)  :', {
    x: 0.5, y: 1.4, w: 12.4, h: 0.45,
    fontFace: FONT, fontSize: 20, italic: true, color: NAVY, margin: 0,
  });
  const rows = [
    [
      { text: 'Element',         options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'Local node 1',    options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'Local node 2',    options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'A  (mm²)',        options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'E  (N/mm²)',      options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
      { text: 'L  (mm)',         options: { bold: true, color: WHITE, fill: { color: NAVY },  align: 'center' } },
    ],
    [{ text: '(1)' }, { text: '1' }, { text: '2' }, { text: '250' }, { text: '2×10⁵' }, { text: '200' }],
    [{ text: '(2)' }, { text: '2' }, { text: '3' }, { text: '150' }, { text: '2×10⁵' }, { text: '150' }],
    [{ text: '(3)' }, { text: '3' }, { text: '4' }, { text: '100' }, { text: '2×10⁵' }, { text: '100' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.95, w: 12.4, colW: [1.7, 2.15, 2.15, 2.1, 2.1, 2.2],
    fontFace: FONT, fontSize: 18, color: BLACK, align: 'center',
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addText('Table 1.1 — Element connectivity of the stepped bar', {
    x: 0.5, y: 4.6, w: 12.4, h: 0.4,
    fontFace: FONT, fontSize: 14, italic: true, color: NAVY, align: 'center', margin: 0,
  });
  bullets(s, [
    'Row per element : global nodes at local 1 and local 2 positions.',
    'Also carries A, E, L (or any element property the code needs).',
    'The FEM software reads this table to map k^{(e)} into K.',
  ], { x: 0.5, y: 5.1, w: 12.4, h: 1.8, fontSize: 18 });
  s.addNotes(
    'This table is the “translator” between local and global numbering. In every commercial FEM code, this is either a spreadsheet, a text file, or a database record. ' +
    'Tell students that “connectivity error” is the most common bug in student projects — a single wrong entry gives a nonsense stiffness.'
  );
}

// ================================================================
// Slide 18 — Half-bandwidth
// ================================================================
function slide_bandwidth() {
  const s = contentSlide('Half-Bandwidth of the Global Stiffness Matrix');
  bullets(s, [
    'A stiffness matrix entry K_{ij} is non-zero only if nodes i and j share an element.',
    'Half-bandwidth  B  =  max ( |i − j| + 1 )  over all connected nodes.',
    'K is symmetric and banded — non-zeros are close to the diagonal.',
    'Solvers exploit banding : storage ∝ N·B  and CPU time ∝ N·B²  (much less than N³).',
    'Small B  →  small memory  and  fast solution  →  desirable.',
  ], { x: 0.5, y: 1.4, w: 6.6, h: 5.4, fontSize: 19 });
  s.addImage({ path: `${FIG}/fig07_bandwidth.png`, x: 7.2, y: 1.4, w: 5.9, h: 3.3 });
  figureCaption(s, 7.2, 4.75, 5.9, 'Fig. 1.7 — Numbering affects the bandwidth of [K]');
  keyPoint(s, 7.2, 5.2, 5.9, 1.75,
    'Rule of thumb',
    'Number adjacent nodes with consecutive numbers → the smaller the maximum node-number difference in any element, the smaller the bandwidth.'
  );
  s.addNotes(
    'Draw the banded pattern on the board and highlight what B really counts — the widest jump between any two connected node numbers, plus 1. ' +
    'The next slide shows how re-sequencing shrinks that jump dramatically.'
  );
}

// ================================================================
// Slide 19 — Node / element resequencing
// ================================================================
function slide_resequencing() {
  const s = contentSlide('Node & Element Resequencing');
  bullets(s, [
    'Same mesh, different node numbers → different bandwidth.',
    'Automatic algorithms (Cuthill–McKee, reverse Cuthill–McKee) reorder nodes to minimize B.',
    'Effect : same physical answer, but far smaller K storage and faster solution.',
    'Always number nodes across the shortest cross-section first, then advance along the length.',
  ], { x: 0.5, y: 1.4, w: 5.9, h: 5.4, fontSize: 18 });
  s.addImage({ path: `${FIG}/fig07_bandwidth.png`, x: 6.55, y: 1.4, w: 6.55, h: 3.7 });
  figureCaption(s, 6.55, 5.15, 6.55, 'Fig. 1.7 — Same mesh, poor (top) vs. good (bottom) numbering');
  keyPoint(s, 6.55, 5.6, 6.55, 1.35,
    'Take-away',
    'Doubling B roughly quadruples the CPU cost — resequencing pays for itself immediately.'
  );
  s.addNotes(
    'Explain that this is not just an academic exercise — commercial software runs a resequencing pass silently. ' +
    'But in coursework, students often hand-number nodes badly; showing them the diagonal-band pattern quickly builds intuition.'
  );
}

// ================================================================
// Slide 20 — Concept of stiffness (spring analogy)
// ================================================================
function slide_spring() {
  const s = contentSlide('Concept of Stiffness — Spring Analogy');
  s.addImage({ path: `${FIG}/fig08_spring.png`, x: 0.5, y: 1.35, w: 8.3, h: 3.5 });
  figureCaption(s, 0.5, 4.85, 8.3, 'Fig. 1.8 — Spring analogy for stiffness');
  boxedFormula(s, 9.0, 1.6, 4.0, 1.0, 'F = k · x', { size: 32 });
  s.addText('F = force,   x = displacement,\nk = stiffness  (N/mm)', {
    x: 9.0, y: 2.7, w: 4.0, h: 1.0,
    fontFace: FONT, fontSize: 18, color: BLACK, align: 'center', margin: 0,
  });
  keyPoint(s, 9.0, 3.8, 4.0, 3.0,
    'Physical meaning',
    'Stiffness = force required to produce a unit displacement.  ' +
    'A big k means a very rigid element; a small k means a floppy element.'
  );
  bullets(s, [
    'Every FEM element behaves like a generalized spring.',
    'Element stiffness matrix k plays the role of the scalar k.',
    'Global K is a network of many such springs joined at nodes.',
  ], { x: 0.5, y: 5.4, w: 8.3, h: 1.5, fontSize: 17 });
  s.addNotes(
    'The spring analogy is the single most powerful mental model in FEM. Emphasize it now, because we will re-use it for the bar (k = AE/L) and later for the beam. ' +
    'Ask students what k physically means : “the force you must apply to stretch it by 1 mm”.'
  );
}

// ================================================================
// Slide 21 — Stiffness of a bar
// ================================================================
function slide_bar_stiffness() {
  const s = contentSlide('Stiffness of a Uniform Bar', true);
  s.addImage({ path: `${FIG}/fig09_bar_element.png`, x: 0.5, y: 1.35, w: 8.3, h: 3.2 });
  figureCaption(s, 0.5, 4.55, 8.3, 'Fig. 1.9 — 1-D bar element parameters');
  boxedFormula(s, 9.0, 1.6, 4.0, 1.15, 'k = A E / L');
  s.addText([
    { text: 'A = area of cross-section (mm²)\n', options: { breakLine: true } },
    { text: 'E = Young’s modulus (N/mm²)\n',     options: { breakLine: true } },
    { text: 'L = length of element (mm)',        options: {} },
  ], { x: 9.0, y: 2.85, w: 4.0, h: 1.6, fontFace: FONT, fontSize: 17, color: BLACK, margin: 0 });
  bullets(s, [
    'Meaning : a stiffer material (large E), a fatter bar (large A) or a shorter bar (small L) all raise k.',
    'From F = k · δ one gets bar elongation δ = F L / (A E).',
    'This scalar k becomes a 2 × 2 matrix once we consider both nodes (next section).',
  ], { x: 0.5, y: 5.05, w: 12.5, h: 1.85, fontSize: 18 });
  s.addNotes(
    'Derive the formula on the board : σ = P/A, ε = δ/L, σ = Eε, so P = (AE/L)·δ. ' +
    'This is the “Hello World” formula of Module 1 — students should be able to write it without hesitation.'
  );
}

// ================================================================
// Slide 22 — Flexibility vs Stiffness
// ================================================================
function slide_flex_stiff() {
  const s = contentSlide('Flexibility  vs.  Stiffness');
  const rows = [
    [
      { text: 'Feature',   options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Stiffness  k',  options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Flexibility  a = 1/k', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Definition' }, { text: 'Force per unit displacement' }, { text: 'Displacement per unit force' }],
    [{ text: 'Units'      }, { text: 'N / mm' },                       { text: 'mm / N' }],
    [{ text: 'Large value means…' }, { text: 'Very rigid element' },   { text: 'Very floppy element' }],
    [{ text: 'System matrix' }, { text: '[K] — used in FEM' }, { text: '[a] = [K]⁻¹' }],
    [{ text: 'Preferred in FEM?' }, { text: 'Yes — sparse, banded, direct assembly' }, { text: 'No — becomes full & harder to assemble' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.0, 4.7, 4.7],
    fontFace: FONT, fontSize: 18, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  keyPoint(s, 0.5, 5.8, 12.4, 1.05,
    'Why FEM prefers the stiffness formulation',
    'The stiffness matrix can be assembled element-by-element and remains sparse & banded.  ' +
    'Flexibility matrices are full matrices — impractical for meshes with thousands of DOFs.'
  );
  s.addNotes(
    'Historically the flexibility method (also called the force method) predates stiffness in structural analysis. ' +
    'FEM won because computers handle sparse matrices efficiently; flexibility gives dense matrices that grow N² in storage.'
  );
}

// ================================================================
// Slide 23 — Boundary conditions overview
// ================================================================
function slide_bc_intro() {
  const s = contentSlide('Types of Boundary Conditions');
  const rows = [
    [
      { text: 'Type',       options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Prescribed', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Example',    options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Essential  (Dirichlet)' }, { text: 'Displacement / temperature at a node' },
     { text: 'Fixed support :  u = 0' }],
    [{ text: 'Natural  (Neumann)' }, { text: 'Force / heat flux at a boundary' },
     { text: 'Applied point load P at free end' }],
    [{ text: 'Single-point constraint' }, { text: 'One DOF fixed at one node' },
     { text: 'u₁ = 0' }],
    [{ text: 'Multi-point constraint' }, { text: 'Relation between several DOFs' },
     { text: 'u₁ = 2 u₂  (rigid link)' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.4, 4.4, 4.6],
    fontFace: FONT, fontSize: 18, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  keyPoint(s, 0.5, 5.6, 12.4, 1.35,
    'Essential vs. Natural — the key distinction',
    'Essential BCs must be enforced explicitly on the assembled K Q = F system (elimination or penalty method).  ' +
    'Natural BCs enter automatically through the load vector F.'
  );
  s.addNotes(
    'A common exam question : classify a given BC as essential or natural. Rule of thumb : if it prescribes a displacement — essential. If it prescribes a force — natural. ' +
    'The elimination and penalty methods (later slides) only deal with essential BCs.'
  );
}

// ================================================================
// Slide 24 — Elasticity : body force, traction, point load
// ================================================================
function slide_loads() {
  const s = contentSlide('Elasticity — External Loads');
  const rows = [
    [
      { text: 'Load type', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Symbol', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Units', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Physical meaning', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Body force' },   { text: 'f  (or  b)' }, { text: 'N/mm³' },
     { text: 'Force per unit volume (gravity, magnetic, centrifugal).' }],
    [{ text: 'Traction' },     { text: 'T' },         { text: 'N/mm²' },
     { text: 'Force per unit surface area (pressure on a face).' }],
    [{ text: 'Concentrated / point load' }, { text: 'P' }, { text: 'N' },
     { text: 'Idealized force applied at a single node.' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.6, 1.8, 1.7, 5.3],
    fontFace: FONT, fontSize: 18, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  keyPoint(s, 0.5, 5.05, 12.4, 1.9,
    'Load vector  F',
    'The consistent nodal load vector for an element combines all three : ' +
    'body-force integral over volume  +  traction integral over surface  +  direct point loads at nodes. ' +
    'Element load vectors are assembled into the global F just like element k’s are assembled into K.'
  );
  s.addNotes(
    'Give simple examples : gravity on a beam is a body force; water pressure on a dam face is a traction; a hammer strike is a point load. ' +
    'In this course, most numerical problems will use only point loads, but students must recognize all three for theory questions.'
  );
}

// ================================================================
// Slide 25 — Stress definitions
// ================================================================
function slide_stress_def() {
  const s = contentSlide('Stress  —  Definition and Notation');
  bullets(s, [
    'Stress  σ  =  internal force per unit area at a point in a body.',
    'Two types :  normal stress (σ) acts perpendicular to a plane, shear stress (τ) acts parallel to it.',
    'At any point in 3-D there are 3 normal + 6 shear components → 9, but symmetry gives 6 independent.',
    'Standard notation  σₓ, σᵧ, σ_z, τ_{xy}, τ_{yz}, τ_{zx}.',
    'Units in SI : N/mm²  =  MPa.',
  ], { fontSize: 20, x: 0.5, y: 1.4, w: 6.6, h: 5.4 });
  s.addImage({ path: `${FIG}/fig10_stress_cube.png`, x: 7.2, y: 1.35, w: 5.9, h: 4.5 });
  figureCaption(s, 7.2, 5.85, 5.9, 'Fig. 1.11 — 3-D stress state on a differential element');
  s.addNotes(
    'Draw a physical picture on the board : cut a machine part; the internal forces you must apply on the cut face to keep it from flying apart, divided by the cut area, give the stress at that point. ' +
    'Emphasize the sign convention : tensile normal stress positive, compressive negative.'
  );
}

// ================================================================
// Slide 26 — Strain definitions
// ================================================================
function slide_strain_def() {
  const s = contentSlide('Strain  —  Definition and Notation');
  bullets(s, [
    'Strain  ε  =  change in length per unit original length (a pure ratio).',
    'Normal strain εₓ, εᵧ, ε_z — stretching / compression of material fibres.',
    'Shear strain γ_{xy}, γ_{yz}, γ_{zx} — angular distortion between two originally perpendicular fibres.',
    'Strain is what the material actually feels; stress is what we compute from it via Hooke’s law.',
    'Dimensionless — usually stated as mm / mm.',
  ], { fontSize: 20, x: 0.5, y: 1.4, w: 6.5, h: 5.4 });
  s.addImage({ path: `${FIG}/fig11_deformation.png`, x: 7.05, y: 1.35, w: 6.0, h: 4.5 });
  figureCaption(s, 7.05, 5.85, 6.0, 'Fig. 1.12 — Normal & shear strains on a 2-D element');
  s.addNotes(
    'Use a rubber-band analogy for normal strain and a stack-of-cards analogy for shear strain. ' +
    'Warn students that engineering shear strain γ is twice the tensorial shear strain ε_{xy} — a classic exam trap.'
  );
}

// ================================================================
// Slide 27 — Strain–displacement (1D)
// ================================================================
function slide_sd_1d() {
  const s = contentSlide('Strain–Displacement Relation  —  1-D', true);
  s.addText('Physical meaning : strain is the spatial rate of change of displacement.', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.5,
    fontFace: FONT, fontSize: 19, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 2.5, 2.1, 8.3, 1.4, 'ε = du / dx', { size: 44 });
  s.addText('u  =  axial displacement,   x  =  axial coordinate', {
    x: 0.5, y: 3.6, w: 12.4, h: 0.5,
    fontFace: FONT, fontSize: 20, color: BLACK, align: 'center', margin: 0,
  });
  bullets(s, [
    'For a bar of length L with node 1 at u₁ and node 2 at u₂,  ε = (u₂ − u₁) / L.',
    'A constant strain over the element implies a linear displacement u(x).',
    'Strain drives stress through Hooke’s law  σ = E ε.',
  ], { x: 0.5, y: 4.4, w: 12.4, h: 2.5, fontSize: 20 });
  s.addNotes(
    'Show the derivation on the board with two nodes and a linear displacement assumption. ' +
    'Point out that this simple relation is the foundation of every 1-D FEM formulation and will re-appear as ε = B q on the next section.'
  );
}

// ================================================================
// Slide 28 — Strain–displacement 2D
// ================================================================
function slide_sd_2d() {
  const s = contentSlide('Strain–Displacement Relations  —  2-D');
  s.addText('u = displacement along x,   v = displacement along y', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.45,
    fontFace: FONT, fontSize: 19, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 1.0, 2.0, 11.3, 3.1,
    'εₓ = ∂u/∂x       εᵧ = ∂v/∂y       γ_{xy} = ∂u/∂y + ∂v/∂x',
    { size: 28 });
  bullets(s, [
    'Three strain components per point → normal strains εₓ, εᵧ and one engineering shear γ_{xy}.',
    'Compactly :  { ε } = [ ∂ ] { u }   where [ ∂ ] is the differential operator matrix.',
    'This 3-vector of strains multiplies the 3×3 material matrix D on the next section.',
  ], { x: 0.5, y: 5.35, w: 12.4, h: 1.55, fontSize: 19 });
  s.addNotes(
    'Sketch a rectangular element and label u and v at each corner; use partial derivatives to arrive at the three strains. ' +
    'Emphasise the physical picture using Fig. 1.12 for the definitions of εₓ, εᵧ and γ_{xy}.'
  );
}

// ================================================================
// Slide 29 — Strain–displacement 3D
// ================================================================
function slide_sd_3d() {
  const s = contentSlide('Strain–Displacement Relations  —  3-D');
  s.addText('u, v, w  =  displacements along x, y, z respectively.', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.4,
    fontFace: FONT, fontSize: 19, italic: true, color: NAVY, margin: 0,
  });
  const rows = [
    [{ text: 'Normal strains', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
     { text: 'Shear strains',  options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } }],
    [{ text: 'εₓ = ∂u/∂x' }, { text: 'γ_{xy} = ∂u/∂y + ∂v/∂x' }],
    [{ text: 'εᵧ = ∂v/∂y' }, { text: 'γ_{yz} = ∂v/∂z + ∂w/∂y' }],
    [{ text: 'ε_z = ∂w/∂z' }, { text: 'γ_{zx} = ∂w/∂x + ∂u/∂z' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.85, w: 12.4, colW: [6.2, 6.2],
    fontFace: FONT, fontSize: 22, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', align: 'center',
    autoPage: false,
  });
  keyPoint(s, 0.5, 4.7, 12.4, 2.2,
    'Six independent strain components',
    'The 6-vector  { ε } = { εₓ  εᵧ  ε_z  γ_{xy}  γ_{yz}  γ_{zx} }ᵀ  ' +
    'multiplies the 6 × 6 elasticity matrix D of the 3-D stress-strain law.'
  );
  s.addNotes(
    'This is the 3-D generalization of the 1-D bar relation. Assure students that the algebra looks big but is a straight extension : one normal strain per axis, one shear strain per plane. ' +
    'Cross-reference the stress cube figure so they see stresses and strains have matching subscripts.'
  );
}

// ================================================================
// Slide 30 — Hooke's law 1D
// ================================================================
function slide_hooke_1d() {
  const s = contentSlide('Hooke’s Law  —  1-D', true);
  boxedFormula(s, 3.0, 1.7, 7.3, 1.4, 'σ = E · ε', { size: 44 });
  s.addText('σ = normal stress (N/mm²),   ε = normal strain (mm/mm),\nE = Young’s modulus of the material (N/mm²)', {
    x: 0.5, y: 3.25, w: 12.4, h: 1.0,
    fontFace: FONT, fontSize: 22, color: BLACK, align: 'center', margin: 0,
  });
  s.addImage({ path: `${FIG}/fig13_stressstrain.png`, x: 4.05, y: 4.3, w: 5.3, h: 2.6 });
  figureCaption(s, 4.05, 6.9, 5.3, 'Fig. 1.14 — Elastic region : slope = E');
  s.addNotes(
    'Stress and strain are proportional inside the elastic region — the line has slope E. Once the yield point is crossed the material behaves non-linearly. ' +
    'Emphasise : all of Module 1 stays inside the elastic region.'
  );
}

// ================================================================
// Slide 31 — Plane stress vs plane strain
// ================================================================
function slide_plane() {
  const s = contentSlide('Hooke’s Law  —  2-D  (Plane Stress  vs.  Plane Strain)');
  s.addImage({ path: `${FIG}/fig12_plane.png`, x: 0.5, y: 1.35, w: 8.0, h: 3.4 });
  figureCaption(s, 0.5, 4.75, 8.0, 'Fig. 1.13 — Plane stress vs plane strain assumptions');
  const rows = [
    [
      { text: 'Case', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Assumption', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Plane stress' }, { text: 'σ_z = τ_{xz} = τ_{yz} = 0   (thin plate)' }],
    [{ text: 'Plane strain' }, { text: 'ε_z = γ_{xz} = γ_{yz} = 0   (long body)' }],
  ];
  s.addTable(rows, {
    x: 8.65, y: 1.4, w: 4.45, colW: [1.6, 2.85],
    fontFace: FONT, fontSize: 15, color: BLACK, border: { pt: 0.6, color: NAVY }, valign: 'middle',
    autoPage: false,
  });
  boxedFormula(s, 8.65, 3.05, 4.45, 3.1,
    'D_ps  =  (E / (1 − ν²)) ·\n[ 1   ν    0        ]\n[ ν   1    0        ]\n[ 0   0   (1−ν)/2 ]',
    { size: 14 });
  bullets(s, [
    'Plane stress → thin plates loaded in-plane (sheet metal, PCB).',
    'Plane strain → long prismatic bodies (dams, tunnels, pipes).',
    'Wrong choice of D matrix → wrong stresses (common exam trap).',
  ], { x: 0.5, y: 5.25, w: 8.0, h: 1.7, fontSize: 17 });
  s.addNotes(
    'Real exam question : “Distinguish between plane stress and plane strain.” Students must recall (i) the physical setup, (ii) which stress/strain vanishes, (iii) which D matrix to use. ' +
    'Point out the two D matrices look similar but the 1/(1−ν²) vs 1/((1+ν)(1−2ν)) factor differs.'
  );
}

// ================================================================
// Slide 32 — 3D Hooke / D matrix
// ================================================================
function slide_hooke_3d() {
  const s = contentSlide('Hooke’s Law  —  3-D  (Elasticity Matrix D)');
  s.addText('{ σ }  =  [ D ]  { ε }        6-vectors of stress and strain', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.5,
    fontFace: FONT, fontSize: 20, italic: true, color: NAVY, align: 'center', margin: 0,
  });
  boxedFormula(s, 0.7, 1.95, 12.0, 3.7,
    'D  =  E / ((1 + ν)(1 − 2ν)) ·\n' +
    '[ 1−ν       ν          ν          0            0            0        ]\n' +
    '[  ν       1−ν         ν          0            0            0        ]\n' +
    '[  ν        ν         1−ν         0            0            0        ]\n' +
    '[  0        0          0     (1−2ν)/2         0            0        ]\n' +
    '[  0        0          0          0       (1−2ν)/2         0        ]\n' +
    '[  0        0          0          0            0       (1−2ν)/2 ]',
    { size: 12 });
  bullets(s, [
    'D is 6 × 6, symmetric, positive definite, function of E and ν only (isotropic material).',
    'For orthotropic / composite materials D becomes fully populated with independent moduli.',
  ], { x: 0.5, y: 5.85, w: 12.4, h: 1.1, fontSize: 17 });
  s.addNotes(
    'Do not derive the D matrix in class — quote it. Students must be able to write the 2-D versions from memory but only recognize the 3-D one. ' +
    'Explain that FEM software actually stores D per material and multiplies B^T D B during element k computation.'
  );
}

// ================================================================
// Slide 33 — Poisson, Lamé, Compatibility
// ================================================================
function slide_poisson_lame() {
  const s = contentSlide('Poisson’s Ratio,  Lamé Constants,  Compatibility');
  const rows = [
    [
      { text: 'Quantity',      options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Symbol',        options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Definition',    options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Typical value',      options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Poisson’s ratio' }, { text: 'ν' },
     { text: 'ν = − (lateral strain) / (axial strain)' }, { text: '≈ 0.3 for steel' }],
    [{ text: 'Lamé constant  λ' }, { text: 'λ' },
     { text: 'λ = E ν / ((1 + ν)(1 − 2ν))' }, { text: '≈ 1.15 × 10⁵ N/mm² (steel)' }],
    [{ text: 'Lamé constant  μ  (shear modulus G)' }, { text: 'μ = G' },
     { text: 'μ = E / (2 (1 + ν))' }, { text: '≈ 7.7 × 10⁴ N/mm² (steel)' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.6, 1.4, 4.4, 3.0],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  keyPoint(s, 0.5, 4.8, 12.4, 2.15,
    'Compatibility equations',
    'Strains derived from a single-valued displacement field automatically satisfy the compatibility conditions. ' +
    'Because FEM interpolates displacement (not stress), compatibility is guaranteed inside every element — this is a big reason FEM is popular over the flexibility method.'
  );
  s.addNotes(
    'Give a physical demo : stretch a rubber band and note it becomes thinner (lateral contraction). That ratio is ν. ' +
    'Explain that Lamé constants are just different combinations of E and ν, chosen so the 3-D stress–strain law looks compact.'
  );
}

// ================================================================
// Slide 34 — 1D bar element setup
// ================================================================
function slide_bar_setup() {
  const s = contentSlide('Deriving [k] for a 1-D Bar Element');
  s.addImage({ path: `${FIG}/fig09_bar_element.png`, x: 0.5, y: 1.35, w: 8.4, h: 3.3 });
  figureCaption(s, 0.5, 4.65, 8.4, 'Fig. 1.9 — 1-D bar element with DOFs and forces');
  keyPoint(s, 9.1, 1.35, 4.0, 3.65,
    'Assumptions',
    '• Uniform cross-section A and material E along L.\n' +
    '• Loading is purely axial.\n' +
    '• Small strains, linear elastic material.\n' +
    '• Displacement varies linearly along the element.'
  );
  bullets(s, [
    'DOFs :  q = { q₁ , q₂ }ᵀ   (axial displacements at the two nodes).',
    'Forces :  f = { f₁ , f₂ }ᵀ   (axial forces at the two nodes).',
    'Goal :  find [k] such that  { f } = [ k ] { q }.',
  ], { x: 0.5, y: 5.15, w: 12.4, h: 1.8, fontSize: 18 });
  s.addNotes(
    'Set the scene clearly : we are going to derive the very first FEM stiffness matrix. Everything in higher-dimensional FEM is built on the same steps used here.'
  );
}

// ================================================================
// Slide 35 — Shape functions
// ================================================================
function slide_shapefn() {
  const s = contentSlide('Shape Functions  N₁  and  N₂', true);
  s.addImage({ path: `${FIG}/fig18_shapefn.png`, x: 0.6, y: 1.35, w: 6.7, h: 4.6 });
  figureCaption(s, 0.6, 5.95, 6.7, 'Fig. 1.10 — Linear shape functions of the 1-D bar element');
  boxedFormula(s, 7.5, 1.55, 5.5, 1.9,
    'N₁ = (1 − ξ) / 2       N₂ = (1 + ξ) / 2',
    { size: 20 });
  s.addText('ξ is the natural coordinate,   −1 ≤ ξ ≤ +1', {
    x: 7.5, y: 3.55, w: 5.5, h: 0.4,
    fontFace: FONT, fontSize: 17, color: BLACK, align: 'center', margin: 0,
  });
  bullets(s, [
    'Interpolate  u(ξ) = N₁ q₁ + N₂ q₂  =  [ N ] { q }.',
    'Kronecker property :  Nᵢ = 1 at node i, 0 at the other node.',
    'Partition of unity  N₁ + N₂ = 1  guarantees rigid-body translation.',
  ], { x: 7.5, y: 4.05, w: 5.5, h: 2.9, fontSize: 16 });
  s.addNotes(
    'Draw the two triangular hat functions on the board and cross-check the Kronecker property. ' +
    'Emphasize that these are the simplest possible shape functions; higher-order elements just have more Nᵢ, but the same properties hold.'
  );
}

// ================================================================
// Slide 36 — B matrix
// ================================================================
function slide_bmatrix() {
  const s = contentSlide('Strain–Displacement Matrix  B');
  s.addText('Strain in the element  =  spatial derivative of displacement :', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.45,
    fontFace: FONT, fontSize: 19, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 0.7, 1.9, 12.0, 1.2,
    'ε  =  du/dx  =  (dN/dx) · q  =  [ B ] · { q }',
    { size: 22 });
  boxedFormula(s, 0.7, 3.25, 12.0, 1.2,
    'B  =  (1 / L) · [ −1    +1 ]',
    { size: 26 });
  bullets(s, [
    'B is constant over the length → element carries constant strain (CST 1-D).',
    'Row size = number of strain components (here 1);  column size = number of DOFs (here 2).',
    'B links the physical strain to the nodal DOFs — the heart of the FEM formulation.',
  ], { x: 0.5, y: 4.6, w: 12.4, h: 2.3, fontSize: 18 });
  s.addNotes(
    'Derive B on the board : dN₁/dx = −1/L, dN₂/dx = +1/L. Point out that ε = B q is used in every element, in every dimension — only the size of B changes.'
  );
}

// ================================================================
// Slide 37 — Potential energy / direct approach
// ================================================================
function slide_pe_direct() {
  const s = contentSlide('Deriving [k] :  Direct  &  Potential-Energy Approaches');
  const rows = [
    [
      { text: 'Direct Approach', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Potential-Energy Approach', options: { bold: true, color: WHITE, fill: { color: MAROON }, align: 'center' } },
    ],
    [{ text: '1.  Assume the bar behaves like a linear spring.' },
     { text: '1.  Write total potential energy  Π = U − W.' }],
    [{ text: '2.  Write  P = k · δ  with  k = AE/L.' },
     { text: '2.  Strain energy  U = ½ ∫ σ ε dV = ½ ∫ EBᵀB dV · qᵀq.' }],
    [{ text: '3.  Consider unit displacement at each node in turn to fill each column of k.' },
     { text: '3.  Work of external forces  W = qᵀ f.' }],
    [{ text: '4.  Combine to get the 2×2 element k.' },
     { text: '4.  Minimise Π :  ∂Π/∂q = 0  →  k q = f  with  k = ∫ Bᵀ D B dV.' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [6.2, 6.2],
    fontFace: FONT, fontSize: 16, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'top', autoPage: false,
  });
  keyPoint(s, 0.5, 5.7, 12.4, 1.25,
    'Both roads lead to the same k',
    'Direct method is intuitive; potential-energy method is general and extends to 2-D, 3-D and non-mechanical FEM.'
  );
  s.addNotes(
    'Tell students the direct method is easy to remember but only works for very simple elements. ' +
    'The potential-energy (variational) approach is what actually powers commercial FEM codes because it works for every element type. ' +
    'For the exam, be ready to sketch either one.'
  );
}

// ================================================================
// Slide 38 — Final k of bar
// ================================================================
function slide_bar_k() {
  const s = contentSlide('Element Stiffness Matrix of a 1-D Bar', true);
  boxedFormula(s, 1.7, 1.55, 9.9, 2.4,
    'k  =  (A E / L)  ·  [  1   −1  ]\n' +
    '                              [ −1    1 ]',
    { size: 28 });
  s.addText('Same result from the direct approach and from  k = ∫ Bᵀ D B dV.', {
    x: 0.5, y: 4.1, w: 12.4, h: 0.45,
    fontFace: FONT, fontSize: 20, italic: true, color: NAVY, align: 'center', margin: 0,
  });
  bullets(s, [
    'k is 2 × 2, symmetric — [ k ] = [ k ]ᵀ.',
    'Sum of every row (and every column) is zero  →  k is singular  →  cannot be inverted before applying BCs.',
    'Diagonal terms +AE/L represent stiffness at each node, off-diagonals −AE/L represent the coupling.',
    'Physical units of every entry :  N/mm.',
  ], { x: 0.5, y: 4.6, w: 12.4, h: 2.3, fontSize: 18 });
  s.addNotes(
    'This 2×2 matrix is the single most important formula of Module 1. ' +
    'Make sure every student writes it down and recognizes it in exam problems. It underlies every worked numerical from here on.'
  );
}

// ================================================================
// Slide 39 — Properties of k / K
// ================================================================
function slide_k_props() {
  const s = contentSlide('Properties of the Stiffness Matrix', true);
  const props = [
    ['Symmetric',      'k = kᵀ  →  storage of only upper (or lower) triangle is enough.'],
    ['Positive semi-definite', 'qᵀ k q ≥ 0 for any q; equals 0 only for rigid-body motions.'],
    ['Singular before BCs', 'Determinant of unconstrained K = 0; must apply essential BCs to invert.'],
    ['Banded',         'Non-zeros clustered near the diagonal — enabled by good node numbering.'],
    ['Sparse',         'Most entries are zero because most node pairs are not connected.'],
    ['Sum of every row = 0', 'Reflects equilibrium — internal forces balance when the body moves rigidly.'],
  ];
  const rows = [[
    { text: 'Property', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    { text: 'Meaning',  options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
  ]];
  props.forEach(([p, m]) => rows.push([
    { text: p, options: { bold: true, color: MAROON, valign: 'middle' } },
    { text: m, options: { color: BLACK, valign: 'middle' } },
  ]));
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.6, 8.8],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'These six properties are almost always asked as a 6-mark VTU question. Rehearse them like the tables of trigonometry — students should recall all six in order.'
  );
}

// ================================================================
// Slide 40 — Properties (contd.) — diagonal, positive
// ================================================================
function slide_k_props2() {
  const s = contentSlide('Properties of  [K]   (Contd.)');
  bullets(s, [
    'All diagonal terms  K_{ii}  >  0 — reflects that pulling a node needs positive force.',
    'Off-diagonal K_{ij} is non-zero only if nodes i and j share an element (connectivity property).',
    'Physical units — every entry has units of stiffness (N/mm for structural problems).',
    'Once essential BCs are applied, [K] becomes positive definite and safely invertible.',
    'Same properties inherited by the global K, which is a sum of the element k’s.',
  ], { fontSize: 20 });
  keyPoint(s, 0.5, 5.9, 12.4, 1.05,
    'Consequence for solvers',
    'Symmetric-positive-definite band matrices allow Cholesky factorization — the workhorse solver in every FEM code.'
  );
  s.addNotes(
    'These are the practical consequences of the properties listed on the previous slide. Emphasize why solvers care : SPD banded means fast, memory-cheap Cholesky.'
  );
}

// ================================================================
// Slide 41 — Assembly diagram
// ================================================================
function slide_assembly() {
  const s = contentSlide('Assembly of the Global Stiffness Matrix');
  s.addImage({ path: `${FIG}/fig14_assembly.png`, x: 0.5, y: 1.35, w: 12.4, h: 4.8 });
  figureCaption(s, 0.5, 6.15, 12.4, 'Fig. 1.15 — Two 2×2 element matrices → 3×3 global K');
  s.addText('Shared DOF at node 2 → its diagonal term picks up contribution from both elements.', {
    x: 0.5, y: 6.55, w: 12.4, h: 0.45,
    fontFace: FONT, fontSize: 18, bold: true, italic: true, color: MAROON, align: 'center', margin: 0,
  });
  s.addNotes(
    'Trace with a finger : k^(1) occupies rows/columns 1–2 of K, k^(2) occupies rows/columns 2–3. ' +
    'Where they overlap at node 2, the two entries add. This is “assembly” — nothing more, nothing less.'
  );
}

// ================================================================
// Slide 42 — Worked assembly example — element matrices
// ================================================================
function slide_assembly_ex1() {
  const s = contentSlide('Worked Example  —  Assembly  (1 / 2)', true);
  keyPoint(s, 0.5, 1.35, 12.4, 1.1,
    'Given',
    'Stepped bar with 3 nodes, 2 elements.  Take k₁ = 200 N/mm, k₂ = 300 N/mm.'
  );
  s.addText('Element (1)  connects nodes 1 – 2  :', {
    x: 0.5, y: 2.6, w: 6.2, h: 0.4,
    fontFace: FONT, fontSize: 18, bold: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 0.5, 3.05, 6.2, 1.65,
    'k^{(1)}  =  200 ·\n[   1   −1 ]\n[ −1    1 ]',
    { size: 18 });
  s.addText('Element (2)  connects nodes 2 – 3  :', {
    x: 6.9, y: 2.6, w: 6.2, h: 0.4,
    fontFace: FONT, fontSize: 18, bold: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 6.9, 3.05, 6.2, 1.65,
    'k^{(2)}  =  300 ·\n[   1   −1 ]\n[ −1    1 ]',
    { size: 18 });
  bullets(s, [
    'Numerically :  k^{(1)}  =  [ 200  −200 ; −200  200 ]   N/mm',
    'Numerically :  k^{(2)}  =  [ 300  −300 ; −300  300 ]   N/mm',
  ], { x: 0.5, y: 4.85, w: 12.4, h: 2.1, fontSize: 18 });
  s.addNotes(
    'Walk through the numbers carefully. Explain that k₁ and k₂ were computed as A₁E₁/L₁ and A₂E₂/L₂ — students should verify one on the side. ' +
    'This slide isolates the element step so that assembly on the next slide is visibly clean.'
  );
}

// ================================================================
// Slide 43 — Worked assembly example — global K
// ================================================================
function slide_assembly_ex2() {
  const s = contentSlide('Worked Example  —  Assembly  (2 / 2)', true);
  s.addText('Add the two element matrices in their global positions :', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.5,
    fontFace: FONT, fontSize: 20, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 1.0, 2.0, 11.3, 3.3,
    'K  =  [  200         −200            0        ]\n' +
    '         [ −200   200+300     −300     ]\n' +
    '         [    0         −300         300      ]   N/mm',
    { size: 18 });
  boxedFormula(s, 1.0, 5.45, 11.3, 1.5,
    'K  =  [  200   −200      0   ]\n' +
    '         [ −200    500   −300 ]\n' +
    '         [    0    −300   300 ]',
    { size: 18, fill: BOX, border: NAVY, color: NAVY });
  s.addNotes(
    'Explain how (200+300) at position (2,2) is exactly the “shared-node” overlap term from Fig. 1.15. ' +
    'Show that the sum of each row is 0 (row-sum property) — a good self-check for exam students.'
  );
}

// ================================================================
// Slide 44 — Global load vector
// ================================================================
function slide_load_vector() {
  const s = contentSlide('Assembly of the Global Load Vector');
  bullets(s, [
    'Element load vector f^{(e)} carries body-force + traction + point-load contributions at its nodes.',
    'Assembly is identical to K : place each entry of f^{(e)} in the global row that corresponds to its DOF.',
    'Where two elements share a node, their nodal forces add up.',
    'Point loads applied directly at a node are inserted straight into F, no integration required.',
  ], { fontSize: 20 });
  boxedFormula(s, 1.5, 5.35, 10.3, 1.6,
    'F  =  Σ  f^{(e)}   (global load vector, size = total DOFs)',
    { size: 22 });
  s.addNotes(
    'Draw the analogy : K is the sum of element k’s in global slots; F is the sum of element f’s in the same slots. ' +
    'Point out that concentrated (nodal) loads bypass the integration step — a good simplification for undergraduate numericals.'
  );
}

// ================================================================
// Slide 45 — System KQ = F
// ================================================================
function slide_system() {
  const s = contentSlide('Global System  :   K Q  =  F', true);
  boxedFormula(s, 1.0, 1.5, 11.3, 1.8, 'K  Q  =  F', { size: 60 });
  const rows = [
    [
      { text: 'Symbol', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Meaning', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Size', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'K' }, { text: 'Global stiffness matrix' }, { text: 'N × N' }],
    [{ text: 'Q' }, { text: 'Unknown nodal displacement vector' }, { text: 'N × 1' }],
    [{ text: 'F' }, { text: 'Known global load vector' }, { text: 'N × 1' }],
  ];
  s.addTable(rows, {
    x: 1.5, y: 3.6, w: 10.3, colW: [2.5, 5.6, 2.2],
    fontFace: FONT, fontSize: 20, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  keyPoint(s, 0.5, 5.9, 12.4, 1.05,
    'Before we can solve KQ = F …',
    'Essential boundary conditions must be applied — otherwise K is singular. Two methods : elimination and penalty.'
  );
  s.addNotes(
    'This is the master FEM equation. Ask students to write it in the middle of a fresh page — literally the centerpiece of every solved problem in Module 1.'
  );
}

// ================================================================
// Slide 46 — BC overview
// ================================================================
function slide_bc_overview() {
  const s = contentSlide('Handling Essential Boundary Conditions');
  const rows = [
    [
      { text: 'Method',              options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Idea',                options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Reaction force',      options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Elimination' },
     { text: 'Delete the row & column of every fixed DOF; solve the reduced system.' },
     { text: 'Recover from the deleted rows after solving.' }],
    [{ text: 'Penalty' },
     { text: 'Add a very stiff spring C to the K_{ii} of the fixed DOF; keep the system size unchanged.' },
     { text: 'Reaction = − C ( Q_i − a ) where a is the prescribed value.' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [2.4, 6.5, 3.5],
    fontFace: FONT, fontSize: 18, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'top', autoPage: false,
  });
  keyPoint(s, 0.5, 5.4, 12.4, 1.55,
    'Which method to pick ?',
    'Elimination is cleaner for hand calculations; penalty is easier for automated codes with many BCs.  ' +
    'Both give the same displacements and reactions when C is chosen large enough.'
  );
  s.addNotes(
    'Introduce the two methods side by side. In the next four slides we will apply each to the same bar problem so the answers can be compared.'
  );
}

// ================================================================
// Slide 47 — Elimination method — steps
// ================================================================
function slide_elim_steps() {
  const s = contentSlide('Elimination Method  —  Steps');
  s.addImage({ path: `${FIG}/fig15_elimination.png`, x: 0.5, y: 1.35, w: 8.4, h: 3.5 });
  figureCaption(s, 0.5, 4.85, 8.4, 'Fig. 1.16 — Row/column deletion for a fixed DOF');
  bullets(s, [
    'Identify every fixed DOF (Q_i = 0 or Q_i = a).',
    'Delete the corresponding rows & columns of K and rows of F.',
    'Solve the reduced K Q = F for the free DOFs.',
    'Back-substitute to compute reactions from the deleted rows.',
  ], { x: 9.0, y: 1.35, w: 4.0, h: 5.4, fontSize: 15 });
  s.addNotes(
    'Emphasize step 4 — reactions are a common exam sub-part. Say aloud : “deleted row of K, times full Q, minus the original F component gives the reaction.” ' +
    'The next slide numeric-ifies these steps.'
  );
}

// ================================================================
// Slide 48 — Elimination — worked numerical
// ================================================================
function slide_elim_worked() {
  const s = contentSlide('Elimination Method  —  Worked Numerical', true);
  s.addText('Given  (from Slide 43) :  K = [200 −200 0 ; −200 500 −300 ; 0 −300 300],  F = {0; 0; 600} N,  Q₁ = 0.', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.6,
    fontFace: FONT, fontSize: 16, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 0.5, 2.0, 6.0, 2.5,
    'Reduced system  (delete row/col 1) :\n' +
    '[  500   −300 ] { Q₂ } = { 0   }\n' +
    '[ −300    300 ] { Q₃ }    { 600 }',
    { size: 14 });
  boxedFormula(s, 6.7, 2.0, 6.3, 2.5,
    'Solve :\n' +
    'Q₂ = 3.0 mm\n' +
    'Q₃ = 5.0 mm',
    { size: 18, fill: BOX, border: NAVY, color: NAVY });
  boxedFormula(s, 0.5, 4.7, 12.5, 2.3,
    'Reaction at node 1 :\n' +
    'R₁ = K row-1 · Q  −  F₁\n' +
    '     = 200(0) + (−200)(3) + 0(5) − 0  =  −600 N   (equal & opposite to load)',
    { size: 16, fill: BOX, border: MAROON, color: MAROON });
  s.addNotes(
    'Walk through the substitution live. Encourage students to verify equilibrium : reaction 600 N up equals applied load 600 N down. ' +
    'This is the fastest way to check any FEM numerical.'
  );
}

// ================================================================
// Slide 49 — Penalty method — steps
// ================================================================
function slide_penalty_steps() {
  const s = contentSlide('Penalty Method  —  Steps and Choice of C');
  s.addImage({ path: `${FIG}/fig16_penalty.png`, x: 0.5, y: 1.35, w: 8.4, h: 3.3 });
  figureCaption(s, 0.5, 4.65, 8.4, 'Fig. 1.17 — Very stiff spring C at the fixed DOF');
  bullets(s, [
    'For every fixed DOF i with prescribed value a :',
    'Add  C  to the diagonal entry  K_{ii}.',
    'Add  C · a  to the right-hand side  F_i.',
    'Choose  C  ≈  10⁴ … 10⁷  ×  max diagonal of K.',
  ], { x: 8.9, y: 1.35, w: 4.2, h: 4.0, fontSize: 15 });
  keyPoint(s, 0.5, 5.2, 12.5, 1.75,
    'Reaction force in penalty method',
    'R_i  =  − C · ( Q_i − a )  →  after solving, C · (Q_i − a) equals the negative of the reaction, so it can be recovered directly.'
  );
  s.addNotes(
    'Give an intuition : we replace the rigid constraint by a very stiff spring; the mathematics keeps the system size unchanged. ' +
    'Warning : if C is too small, the constraint leaks; if C is too big, K becomes numerically ill-conditioned.'
  );
}

// ================================================================
// Slide 50 — Penalty method — worked
// ================================================================
function slide_penalty_worked() {
  const s = contentSlide('Penalty Method  —  Worked Numerical', true);
  s.addText('Same bar, same K, same F.  Apply Q₁ = 0 by adding C = 10⁸ N/mm at K₁₁.', {
    x: 0.5, y: 1.35, w: 12.4, h: 0.5,
    fontFace: FONT, fontSize: 16, italic: true, color: NAVY, margin: 0,
  });
  boxedFormula(s, 0.5, 1.9, 12.4, 2.4,
    'Modified system  :\n' +
    '[ 200 + 10⁸    −200          0     ] { Q₁ }   { 0 + 10⁸·0 }\n' +
    '[   −200         500      −300   ] { Q₂ } = {       0        }\n' +
    '[      0        −300       300   ] { Q₃ }   {     600         }',
    { size: 14 });
  boxedFormula(s, 0.5, 4.45, 6.0, 2.5,
    'Solve :\n' +
    'Q₁  ≈  6 × 10⁻⁶ mm  ≈  0\n' +
    'Q₂  ≈  3.0 mm\n' +
    'Q₃  ≈  5.0 mm',
    { size: 17, fill: BOX, border: NAVY, color: NAVY });
  boxedFormula(s, 6.7, 4.45, 6.3, 2.5,
    'Reaction at node 1  :\n' +
    'R₁  ≈  − C · (Q₁ − 0)\n' +
    '     ≈  −600 N',
    { size: 17, fill: BOX, border: MAROON, color: MAROON });
  s.addNotes(
    'Same displacements and reaction as elimination method, up to the small residual  Q₁  ≈  6 × 10⁻⁶ mm. ' +
    'Point out that this residual is the price of not enforcing the constraint exactly — negligible for engineering purposes.'
  );
}

// ================================================================
// Slide 51 — Comparison table
// ================================================================
function slide_compare_bc() {
  const s = contentSlide('Comparison  —  Elimination  vs.  Penalty', true);
  const rows = [
    [
      { text: 'Aspect',            options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Elimination',       options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
      { text: 'Penalty',           options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    ],
    [{ text: 'Size of system' }, { text: 'Reduced (N − r)' }, { text: 'Unchanged (N)' }],
    [{ text: 'Constraint enforced' }, { text: 'Exactly' }, { text: 'Approximately  (Q_i ≈ a)' }],
    [{ text: 'Coding effort' }, { text: 'Requires row/col deletion — harder to automate' }, { text: 'Simple K_{ii} update — easy to automate' }],
    [{ text: 'Numerical conditioning' }, { text: 'No conditioning penalty' }, { text: 'Large C → ill-conditioning risk' }],
    [{ text: 'Recovery of reactions' }, { text: 'Uses deleted equations' }, { text: 'R_i = − C (Q_i − a)' }],
    [{ text: 'Best for' }, { text: 'Hand calculations, small numericals' }, { text: 'Big commercial codes with many BCs' }],
  ];
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [3.4, 4.5, 4.5],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.75, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'This comparison table is a common exam question (6–8 marks). Encourage students to memorize the six rows in order and be ready to give one line per row.'
  );
}

// ================================================================
// Slide 52 — Module summary mind map
// ================================================================
function slide_mindmap() {
  const s = contentSlide('Module 1 Summary  —  Mind Map');
  s.addImage({ path: `${FIG}/fig17_mindmap.png`, x: 0.7, y: 1.35, w: 11.9, h: 5.4 });
  figureCaption(s, 0.7, 6.8, 11.9, 'Fig. 1.18 — Overview of all seven topics of Module 1');
  s.addNotes(
    'Go through each spoke in turn as a quick oral recap. Ask a student to name one keyword from each branch — this is the ideal last-slide-before-the-questions review.'
  );
}

// ================================================================
// Slide 53 — Likely VTU exam questions
// ================================================================
function slide_exam_questions() {
  const s = contentSlide('Likely VTU Exam Questions  —  BME701 Module 1', true);
  const qs = [
    ['1', 'Explain the general procedure of the Finite Element Method with a neat flow chart.', '08 Marks'],
    ['2', 'Distinguish between analytical and numerical (FEM) methods with examples.',           '06 Marks'],
    ['3', 'Define discretization.  Explain the different types of elements used in FEM.',          '06 Marks'],
    ['4', 'Explain node & element connectivity, half-bandwidth and the need for resequencing.', '08 Marks'],
    ['5', 'Derive the stiffness matrix of a 1-D bar element using the direct approach.',        '10 Marks'],
    ['6', 'Derive the stiffness matrix of a 1-D bar element using the potential-energy approach.', '10 Marks'],
    ['7', 'List and explain any six properties of the stiffness matrix.',                        '06 Marks'],
    ['8', 'Write the strain–displacement and stress–strain relations for 1-D, 2-D and 3-D cases.', '08 Marks'],
    ['9', 'Distinguish between plane stress and plane strain with neat sketches.',               '06 Marks'],
    ['10', 'Apply the elimination method to a 3-node stepped bar and find nodal displacements.', '10 Marks'],
    ['11', 'Apply the penalty method to the same bar and compare with the elimination result.',  '10 Marks'],
    ['12', 'Write short notes on : (a) essential vs. natural BCs, (b) Poisson’s ratio, (c) Lamé constants.', '06 Marks'],
  ];
  const rows = [[
    { text: 'Q. No.',   options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    { text: 'Question', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    { text: 'Marks',    options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
  ]];
  qs.forEach(([n, q, m]) => rows.push([
    { text: n, options: { bold: true, color: MAROON, align: 'center', valign: 'middle' } },
    { text: q, options: { color: BLACK, valign: 'middle' } },
    { text: m, options: { bold: true, color: NAVY, align: 'center', valign: 'middle' } },
  ]));
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [1.0, 9.4, 2.0],
    fontFace: FONT, fontSize: 14, color: BLACK,
    border: { pt: 0.6, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'These twelve questions cover every rubric that has appeared in the last five VTU papers on Module 1. ' +
    'Ask students to attempt at least numbers 5, 8 and 10 in writing before the next class.'
  );
}

// ================================================================
// Slide 54 — Formula sheet
// ================================================================
function slide_formula_sheet() {
  const s = contentSlide('Module 1  —  One-Page Formula Sheet');
  const cells = [
    ['Bar stiffness',       'k = A E / L'],
    ['Bar strain',          'ε  =  du/dx  =  (u₂ − u₁) / L'],
    ['Shape functions',     'N₁ = (1 − ξ)/2,   N₂ = (1 + ξ)/2'],
    ['Strain–displacement B','B = (1/L) [ −1   +1 ]'],
    ['Element stiffness',   'k = ∫ Bᵀ D B dV  →  (AE/L)[1 −1; −1 1]'],
    ['Hooke, 1-D',          'σ = E ε'],
    ['Plane stress D',      'D = (E / (1 − ν²)) · [ 1  ν  0 ; ν  1  0 ; 0  0  (1−ν)/2 ]'],
    ['Lamé constants',      'λ = Eν / ((1+ν)(1−2ν)),   μ = E / (2(1+ν))'],
    ['Global system',       'K Q = F'],
    ['Penalty modification','K_{ii} ← K_{ii} + C,   F_i ← F_i + C·a'],
    ['Penalty reaction',    'R_i = − C ( Q_i − a )'],
  ];
  const rows = [[
    { text: 'Concept', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    { text: 'Formula', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
  ]];
  cells.forEach(([c, f]) => rows.push([
    { text: c, options: { bold: true, color: MAROON, valign: 'middle' } },
    { text: f, options: { color: BLACK, valign: 'middle' } },
  ]));
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [4.4, 8.0],
    fontFace: FONT, fontSize: 15, color: BLACK,
    border: { pt: 0.6, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addNotes(
    'This is the “one-glance” page students should photograph and keep on their phones. Encourage them to write it out from memory the night before the exam.'
  );
}

// ================================================================
// Slide 55 — References
// ================================================================
function slide_references() {
  const s = contentSlide('References');
  const refs = [
    ['1', 'D. L. Logan, A First Course in the Finite Element Method, Cengage, 6th ed.'],
    ['2', 'T. R. Chandrupatla & A. D. Belegundu, Introduction to Finite Elements in Engineering, Pearson.'],
    ['3', 'S. S. Rao, The Finite Element Method in Engineering, Butterworth-Heinemann, 6th ed.'],
    ['4', 'P. Seshu, Textbook of Finite Element Analysis, PHI Learning.'],
    ['5', 'K.-J. Bathe, Finite Element Procedures, Prentice Hall (advanced).'],
    ['6', 'VTU BME701 – Finite Element Methods, official syllabus, 2022 scheme.'],
    ['7', 'ANSYS Inc., Structural Analysis Theory Reference (online documentation).'],
  ];
  const rows = [[
    { text: '#',       options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
    { text: 'Reference', options: { bold: true, color: WHITE, fill: { color: NAVY }, align: 'center' } },
  ]];
  refs.forEach(([n, r]) => rows.push([
    { text: n, options: { bold: true, color: MAROON, align: 'center' } },
    { text: r, options: { color: BLACK } },
  ]));
  s.addTable(rows, {
    x: 0.5, y: 1.4, w: 12.4, colW: [0.9, 11.5],
    fontFace: FONT, fontSize: 17, color: BLACK,
    border: { pt: 0.6, color: NAVY }, valign: 'middle', autoPage: false,
  });
  s.addText('Thank you.    Any questions ?', {
    x: 0.5, y: 6.35, w: 12.4, h: 0.6,
    fontFace: FONT, fontSize: 26, bold: true, italic: true, color: MAROON, align: 'center', margin: 0,
  });
  s.addNotes(
    'Give the class two minutes to note the references. Encourage them to read at least Logan Chapter 1 and Chandrupatla Chapter 1 before the next lecture.'
  );
}

// ================================================================
// BUILD ALL
// ================================================================
[
  slide_title,
  slide_syllabus,
  slide_outcomes,
  slide_what_is_fem,
  slide_why_fem,
  slide_analytical_vs_numerical,
  slide_continuum,
  slide_flowchart,
  slide_applications,
  slide_apps_domains,
  slide_apps_extra,
  slide_pros_cons,
  slide_discretization,
  slide_element_types,
  slide_stepped_bar,
  slide_local_global,
  slide_connectivity,
  slide_bandwidth,
  slide_resequencing,
  slide_spring,
  slide_bar_stiffness,
  slide_flex_stiff,
  slide_bc_intro,
  slide_loads,
  slide_stress_def,
  slide_strain_def,
  slide_sd_1d,
  slide_sd_2d,
  slide_sd_3d,
  slide_hooke_1d,
  slide_plane,
  slide_hooke_3d,
  slide_poisson_lame,
  slide_bar_setup,
  slide_shapefn,
  slide_bmatrix,
  slide_pe_direct,
  slide_bar_k,
  slide_k_props,
  slide_k_props2,
  slide_assembly,
  slide_assembly_ex1,
  slide_assembly_ex2,
  slide_load_vector,
  slide_system,
  slide_bc_overview,
  slide_elim_steps,
  slide_elim_worked,
  slide_penalty_steps,
  slide_penalty_worked,
  slide_compare_bc,
  slide_mindmap,
  slide_exam_questions,
  slide_formula_sheet,
  slide_references,
].forEach(fn => fn());

pres.writeFile({ fileName: OUT })
    .then(f => console.log('WROTE', f, 'slides:', SLIDE_N));
